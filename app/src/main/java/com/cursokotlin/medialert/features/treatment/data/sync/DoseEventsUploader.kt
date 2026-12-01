package com.cursokotlin.medialert.features.treatment.data.sync

import androidx.room.withTransaction
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.features.treatment.data.datasources.local.TreatmentDatabase
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.DoseDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.PendingDoseEventDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PendingDoseEventEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.api.TreatmentApi
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.mapper.toEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.DoseEventDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.DoseEventsRequestDto
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** Envía a la API las respuestas guardadas en el celular y guarda cómo quedó cada toma. */
@Singleton
class DoseEventsUploader @Inject constructor(
    private val database: TreatmentDatabase,
    private val pendingDao: PendingDoseEventDao,
    private val doseDao: DoseDao,
    private val api: TreatmentApi,
) {

    suspend fun upload(): AppResult<Unit> {
        val pending = pendingDao.getAll()
        if (pending.isEmpty()) return AppResult.Success(Unit)

        return safeApiCall {
            val response = api.sendDoseEvents(DoseEventsRequestDto(pending.map { it.toDto() }))
            val doseIdByEvent = pending.associate { it.id to it.doseId }
            database.withTransaction {
                // La API responde con el estado final de cada toma: si rechazó una respuesta, la toma regresa a como estaba
                doseDao.upsertAll(response.resultados.mapNotNull { it.toma?.toEntity() })
                val sinToma = response.resultados.filter { it.toma == null }.mapNotNull { doseIdByEvent[it.id] }
                if (sinToma.isNotEmpty()) doseDao.clearPendingSync(sinToma)
                pendingDao.deleteByIds(response.resultados.map { it.id })
            }
        }
    }

    private fun PendingDoseEventEntity.toDto() = DoseEventDto(
        id = id,
        tomaId = doseId,
        tipo = when (DoseAction.valueOf(action)) {
            DoseAction.TAKE -> "TOMAR"
            DoseAction.POSTPONE -> "POSPONER"
            DoseAction.SKIP -> "OMITIR"
        },
        ocurridoEn = Instant.ofEpochMilli(occurredAtMillis).toString(),
    )
}
