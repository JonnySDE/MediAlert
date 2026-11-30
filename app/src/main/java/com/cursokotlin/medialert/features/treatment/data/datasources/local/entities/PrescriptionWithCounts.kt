package com.cursokotlin.medialert.features.treatment.data.datasources.local.entities

import androidx.room.Embedded

/**
 * Receta con sus conteos calculados desde la tabla de tomas.
 * Así el progreso cambia en cuanto el paciente responde, aunque no haya internet.
 */
data class PrescriptionWithCounts(
    @Embedded val prescription: PrescriptionEntity,
    val takenDoses: Int,
    val skippedDoses: Int,
    val missedDoses: Int,
)
