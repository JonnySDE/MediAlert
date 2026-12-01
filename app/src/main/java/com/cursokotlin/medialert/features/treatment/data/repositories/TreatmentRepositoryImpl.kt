package com.cursokotlin.medialert.features.treatment.data.repositories

import androidx.room.withTransaction
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.features.treatment.data.datasources.local.SyncStateLocalDataSource
import com.cursokotlin.medialert.features.treatment.data.datasources.local.TreatmentDatabase
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.DoseDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.PendingDoseEventDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.PrescriptionDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PendingDoseEventEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.local.mapper.toDomain
import com.cursokotlin.medialert.features.treatment.data.datasources.local.mapper.toEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.api.TreatmentApi
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.mapper.toEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.StartTreatmentRequestDto
import com.cursokotlin.medialert.features.treatment.data.sync.DoseEventsScheduler
import com.cursokotlin.medialert.features.treatment.data.sync.DoseEventsUploader
import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionFilter
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.treatment.domain.policies.DoseAnswerPolicy
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class TreatmentRepositoryImpl @Inject constructor(
    private val database: TreatmentDatabase,
    private val prescriptionDao: PrescriptionDao,
    private val doseDao: DoseDao,
    private val pendingDao: PendingDoseEventDao,
    private val api: TreatmentApi,
    private val syncState: SyncStateLocalDataSource,
    private val uploader: DoseEventsUploader,
    private val scheduler: DoseEventsScheduler,
    private val timeSource: TimeSource,
) : TreatmentRepository {

    override fun observeDoses(fromMillis: Long, toMillis: Long): Flow<List<Dose>> =
        doseDao.observeBetween(fromMillis, toMillis).map { doses -> doses.map { it.toDomain() } }

    override fun observeDose(id: String): Flow<Dose?> = doseDao.observeById(id).map { it?.toDomain() }

    override fun observeDosesForReminders(fromMillis: Long, toMillis: Long): Flow<List<Dose>> =
        doseDao.observeAllBetween(fromMillis, toMillis).map { doses -> doses.map { it.toDomain() } }

    override fun observePrescriptions(filter: PrescriptionFilter): Flow<List<Prescription>> =
        prescriptionDao.observeByStatus(filter.statuses()).map { list -> list.map { it.toDomain() } }

    override fun observePrescription(id: String): Flow<Prescription?> =
        prescriptionDao.observeById(id).map { it?.toDomain() }

    // Cumplimiento calculado con las tomas guardadas, así también se ve sin internet
    override suspend fun getAdherence(): AppResult<Adherence> = AppResult.Success(
        Adherence.of(
            taken = doseDao.countByStatus(DoseStatus.TAKEN.name),
            skipped = doseDao.countByStatus(DoseStatus.SKIPPED.name),
            missed = doseDao.countByStatus(DoseStatus.MISSED.name),
        ),
    )

    override suspend fun sync(): AppResult<Unit> {
        // Primero se envían las respuestas pendientes, para que la API no las sobrescriba
        uploader.upload()
        return safeApiCall {
            val response = api.sync(since = syncState.lastServerTime())
            // Todo o nada: si algo falla a la mitad, la base local queda como estaba
            database.withTransaction {
                prescriptionDao.upsertAll(response.recetas.map { it.toEntity() })
                // No se pisan las tomas que el paciente respondió sin internet y aún no se envían
                val pending = doseDao.pendingSyncIds().toSet()
                doseDao.upsertAll(response.tomas.filterNot { it.id in pending }.map { it.toEntity() })
            }
            syncState.saveLastServerTime(response.horaServidor)
        }
    }

    override suspend fun startTreatment(prescriptionId: String, firstDoseAtMillis: Long): AppResult<Unit> {
        val started = safeApiCall {
            api.startTreatment(prescriptionId, StartTreatmentRequestDto(Instant.ofEpochMilli(firstDoseAtMillis).toString()))
        }
        // La API ya generó las tomas: se traen con la sincronización normal
        return if (started is AppResult.Failure) started else sync()
    }

    override suspend fun answerDose(doseId: String, action: DoseAction): AppResult<Unit> {
        val entity = doseDao.getById(doseId)
            ?: return AppResult.Failure(AppError.Server("No encontramos esta toma, actualiza la pantalla."))
        val now = timeSource.nowMillis()
        val dose = entity.toDomain()
        DoseAnswerPolicy.rejectionReason(dose, action, now)?.let { return AppResult.Failure(AppError.Server(it)) }

        // Se guarda en el celular de inmediato; la API la recibe en cuanto haya internet
        database.withTransaction {
            doseDao.upsertAll(listOf(DoseAnswerPolicy.apply(dose, action, now).toEntity(entity.updatedAtMillis)))
            pendingDao.insert(PendingDoseEventEntity(UUID.randomUUID().toString(), doseId, action.name, now))
        }
        scheduler.schedule()
        return AppResult.Success(Unit)
    }

    private fun PrescriptionFilter.statuses(): List<String> = when (this) {
        PrescriptionFilter.ACTIVE -> listOf(PrescriptionStatus.PENDING_START, PrescriptionStatus.IN_PROGRESS)
        PrescriptionFilter.HISTORY -> listOf(PrescriptionStatus.FINISHED, PrescriptionStatus.CANCELLED)
    }.map { it.name }
}
