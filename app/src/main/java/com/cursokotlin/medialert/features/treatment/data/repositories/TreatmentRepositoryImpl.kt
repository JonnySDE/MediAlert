package com.cursokotlin.medialert.features.treatment.data.repositories

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.DoseDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.PrescriptionDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.mapper.toDomain
import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionFilter
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TreatmentRepositoryImpl @Inject constructor(
    private val prescriptionDao: PrescriptionDao,
    private val doseDao: DoseDao,
) : TreatmentRepository {

    override fun observeDoses(fromMillis: Long, toMillis: Long): Flow<List<Dose>> =
        doseDao.observeBetween(fromMillis, toMillis).map { doses -> doses.map { it.toDomain() } }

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

    // Commit 2: GET /patient/sync y guardar en Room
    override suspend fun sync(): AppResult<Unit> = notReadyYet()

    // Commit 3: POST /patient/prescriptions/{id}/start
    override suspend fun startTreatment(prescriptionId: String, firstDoseAtMillis: Long): AppResult<Unit> =
        notReadyYet()

    // Commit 4: guardar en Room y enviar con WorkManager a POST /patient/dose-events
    override suspend fun answerDose(doseId: String, action: DoseAction): AppResult<Unit> = notReadyYet()

    private fun notReadyYet(): AppResult<Unit> =
        AppResult.Failure(AppError.Server("Esta función todavía no está conectada con la API"))

    private fun PrescriptionFilter.statuses(): List<String> = when (this) {
        PrescriptionFilter.ACTIVE -> listOf(PrescriptionStatus.PENDING_START, PrescriptionStatus.IN_PROGRESS)
        PrescriptionFilter.HISTORY -> listOf(PrescriptionStatus.FINISHED, PrescriptionStatus.CANCELLED)
    }.map { it.name }
}
