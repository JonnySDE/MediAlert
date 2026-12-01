package com.cursokotlin.medialert.features.treatment.domain.policies

import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus

/**
 * Reglas para responder una toma. Son las mismas que aplica la API, así la app puede
 * responder sin internet y mostrar el resultado de inmediato.
 */
object DoseAnswerPolicy {

    const val POSTPONE_MINUTES = 15L
    private const val MINUTE_MS = 60_000L

    /** Devuelve el motivo por el que no se puede responder, o null si la respuesta es válida. */
    fun rejectionReason(dose: Dose, action: DoseAction, nowMillis: Long): String? {
        // La API acepta respuestas desde la tolerancia antes de la toma hasta su límite
        val tolerance = dose.responseDeadlineMillis - dose.scheduledAtMillis
        return when {
            dose.status != DoseStatus.PENDING -> "Esta toma ya fue respondida."
            nowMillis < dose.scheduledAtMillis - tolerance -> "Todavía no es hora de esta toma."
            nowMillis > dose.responseDeadlineMillis -> "Esta toma ya no se puede responder."
            action == DoseAction.POSTPONE && dose.postponements >= dose.maxPostponements ->
                "Ya pospusiste esta toma ${dose.maxPostponements} veces."
            else -> null
        }
    }

    /** Cómo queda la toma en el celular mientras la respuesta llega a la API. */
    fun apply(dose: Dose, action: DoseAction, nowMillis: Long): Dose = when (action) {
        DoseAction.TAKE -> dose.copy(status = DoseStatus.TAKEN, takenAtMillis = nowMillis, postponedUntilMillis = null, pendingSync = true)
        DoseAction.SKIP -> dose.copy(status = DoseStatus.SKIPPED, postponedUntilMillis = null, pendingSync = true)
        DoseAction.POSTPONE -> dose.copy(
            postponements = dose.postponements + 1,
            postponedUntilMillis = nowMillis + POSTPONE_MINUTES * MINUTE_MS,
            pendingSync = true,
        )
    }
}
