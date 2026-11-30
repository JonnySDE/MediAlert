package com.cursokotlin.medialert.features.treatment.data.datasources.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Copia local de una toma. status guarda el nombre de DoseStatus (PENDING, TAKEN…). */
@Entity(
    tableName = "doses",
    indices = [Index("prescriptionId"), Index("scheduledAtMillis")],
)
data class DoseEntity(
    @PrimaryKey val id: String,
    val prescriptionId: String,
    val medication: String,
    val dose: String,
    val instructions: String?,
    val scheduledAtMillis: Long,
    val status: String,
    val takenAtMillis: Long?,
    val postponements: Int,
    val maxPostponements: Int,
    val postponedUntilMillis: Long?,
    val responseDeadlineMillis: Long,
    /** true mientras la respuesta del paciente no se haya enviado a la API. */
    val pendingSync: Boolean = false,
    val updatedAtMillis: Long,
)
