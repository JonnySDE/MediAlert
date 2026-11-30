package com.cursokotlin.medialert.features.treatment.domain.entities

enum class PrescriptionStatus { PENDING_START, IN_PROGRESS, FINISHED, CANCELLED }

/** ACTIVE = por iniciar o en curso (Mis recetas). HISTORY = finalizadas o canceladas (Historial). */
enum class PrescriptionFilter { ACTIVE, HISTORY }

/** Receta que el médico envió al paciente. Las fechas son milisegundos epoch en UTC. */
data class Prescription(
    val id: String,
    val medication: String,
    val dose: String,
    val intervalHours: Int,
    val durationDays: Int,
    val instructions: String?,
    val status: PrescriptionStatus,
    val doctorName: String,
    val totalDoses: Int,
    val takenDoses: Int,
    val skippedDoses: Int,
    val missedDoses: Int,
    /** Porcentaje de cumplimiento; null mientras no haya tomas resueltas. */
    val adherence: Int?,
    val createdAtMillis: Long,
    val startedAtMillis: Long?,
    val endsAtMillis: Long?,
    val finishedAtMillis: Long?,
    val cancelledAtMillis: Long?,
)
