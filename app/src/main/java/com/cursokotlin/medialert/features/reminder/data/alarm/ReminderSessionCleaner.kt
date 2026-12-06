package com.cursokotlin.medialert.features.reminder.data.alarm

import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.core.session.SessionCleaner
import com.cursokotlin.medialert.features.reminder.domain.repositories.ReminderScheduler
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObserveDosesForRemindersUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Al cerrar sesión quita las alarmas programadas. Corre antes de borrar las tomas, porque las necesita. */
class ReminderSessionCleaner @Inject constructor(
    private val observeDoses: ObserveDosesForRemindersUseCase,
    private val scheduler: ReminderScheduler,
    private val timeSource: TimeSource,
) : SessionCleaner {

    override val order = 0

    override suspend fun clear() {
        val now = timeSource.nowMillis()
        // Solo hay alarmas de las próximas 48 horas; se toma un margen hacia los dos lados
        observeDoses(now - DAY_MS, now + 3 * DAY_MS).first().forEach { scheduler.cancel(it.id) }
    }

    private companion object {
        const val DAY_MS = 24 * 3_600_000L
    }
}
