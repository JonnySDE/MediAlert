package com.cursokotlin.medialert.features.treatment.data.datasources.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Respuesta del paciente (Tomar, Posponer u Omitir) que todavía no llega a la API.
 * El id se genera en el celular: si se reenvía, la API reconoce que es la misma y no la duplica.
 */
@Entity(tableName = "pending_dose_events")
data class PendingDoseEventEntity(
    @PrimaryKey val id: String,
    val doseId: String,
    /** Nombre de DoseAction: TAKE, POSTPONE o SKIP. */
    val action: String,
    val occurredAtMillis: Long,
)
