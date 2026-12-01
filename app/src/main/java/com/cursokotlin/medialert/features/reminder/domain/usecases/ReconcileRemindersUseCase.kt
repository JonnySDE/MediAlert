package com.cursokotlin.medialert.features.reminder.domain.usecases

import com.cursokotlin.medialert.features.reminder.domain.repositories.ReminderScheduler
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import javax.inject.Inject

/**
 * Deja las alarmas del celular de acuerdo con las tomas guardadas: programa las pendientes de las
 * próximas horas (o su nueva hora si se pospusieron) y quita las respondidas, perdidas o canceladas.
 */
class ReconcileRemindersUseCase @Inject constructor(
    private val scheduler: ReminderScheduler,
) {
    /** Devuelve cuántas alarmas quedaron programadas. */
    operator fun invoke(doses: List<Dose>, nowMillis: Long): Int {
        var scheduled = 0
        for (dose in doses) {
            val ringAt = dose.postponedUntilMillis ?: dose.scheduledAtMillis
            if (dose.status == DoseStatus.PENDING && ringAt > nowMillis && ringAt <= nowMillis + WINDOW_MS) {
                scheduler.schedule(dose.id, ringAt)
                scheduled++
            } else {
                scheduler.cancel(dose.id)
            }
        }
        return scheduled
    }

    companion object {
        /** Solo se programan las próximas 48 horas: Android limita cuántas alarmas puede tener una app. */
        const val WINDOW_MS = 48 * 3_600_000L
    }
}
