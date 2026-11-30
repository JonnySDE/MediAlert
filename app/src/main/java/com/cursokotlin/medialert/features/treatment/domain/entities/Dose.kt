package com.cursokotlin.medialert.features.treatment.domain.entities

enum class DoseStatus { PENDING, TAKEN, SKIPPED, MISSED, CANCELLED }

/** Respuestas del paciente a un recordatorio: Tomar, Posponer u Omitir. */
enum class DoseAction { TAKE, POSTPONE, SKIP }

/** Una toma programada de una receta. Las fechas son milisegundos epoch en UTC. */
data class Dose(
    val id: String,
    val prescriptionId: String,
    val medication: String,
    val dose: String,
    val instructions: String?,
    val scheduledAtMillis: Long,
    val status: DoseStatus,
    val takenAtMillis: Long?,
    val postponements: Int,
    val maxPostponements: Int,
    val postponedUntilMillis: Long?,
    /** Si no hay respuesta antes de esta hora, la toma se marca como perdida. */
    val responseDeadlineMillis: Long,
    /** true = la respuesta se guardó sin internet y todavía no llega a la API. */
    val pendingSync: Boolean,
)
