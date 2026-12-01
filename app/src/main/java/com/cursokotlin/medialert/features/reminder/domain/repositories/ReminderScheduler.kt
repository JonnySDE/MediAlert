package com.cursokotlin.medialert.features.reminder.domain.repositories

/** Programa la alarma de cada toma en el celular, para que suene aunque la app esté cerrada. */
interface ReminderScheduler {
    fun schedule(doseId: String, atMillis: Long)
    fun cancel(doseId: String)
}
