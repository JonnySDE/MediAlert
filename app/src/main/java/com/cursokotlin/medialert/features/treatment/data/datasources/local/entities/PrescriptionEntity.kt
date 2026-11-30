package com.cursokotlin.medialert.features.treatment.data.datasources.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Copia local de una receta. status guarda el nombre de PrescriptionStatus (PENDING_START, IN_PROGRESS…). */
@Entity(tableName = "prescriptions", indices = [Index("status")])
data class PrescriptionEntity(
    @PrimaryKey val id: String,
    val medication: String,
    val dose: String,
    val intervalHours: Int,
    val durationDays: Int,
    val instructions: String?,
    val status: String,
    val doctorName: String,
    /** Total de tomas que tendrá la receta; antes de iniciarla todavía no hay tomas guardadas. */
    val totalDoses: Int,
    val createdAtMillis: Long,
    val startedAtMillis: Long?,
    val endsAtMillis: Long?,
    val finishedAtMillis: Long?,
    val cancelledAtMillis: Long?,
    val updatedAtMillis: Long,
)
