package com.cursokotlin.medialert.features.reminder.data.alarm

import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.features.reminder.domain.usecases.ReconcileRemindersUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObserveDosesForRemindersUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mantiene las alarmas al día: cada vez que cambian las tomas guardadas (sincronización, respuesta,
 * tratamiento iniciado o cancelado) vuelve a programarlas. Cada media hora recorre la ventana de 48 horas.
 */
@Singleton
class ReminderPlanner @Inject constructor(
    private val observeDoses: ObserveDosesForRemindersUseCase,
    private val reconcile: ReconcileRemindersUseCase,
    private val timeSource: TimeSource,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var started = false

    @OptIn(ExperimentalCoroutinesApi::class)
    @Synchronized
    fun start() {
        if (started) return
        started = true
        scope.launch {
            ticks().flatMapLatest { now -> window(now) }.collect { doses -> reconcile(doses, timeSource.nowMillis()) }
        }
    }

    /** Para cuando no hay app abierta, por ejemplo después de reiniciar el celular. */
    suspend fun reconcileNow() {
        val now = timeSource.nowMillis()
        reconcile(window(now).first(), now)
    }

    // Incluye unas horas hacia atrás para quitar alarmas de tomas que ya se respondieron o cancelaron
    private fun window(now: Long) = observeDoses(now - LOOKBACK_MS, now + ReconcileRemindersUseCase.WINDOW_MS)

    private fun ticks() = flow {
        while (true) {
            emit(timeSource.nowMillis())
            delay(REFRESH_MS)
        }
    }

    private companion object {
        const val LOOKBACK_MS = 3 * 3_600_000L
        const val REFRESH_MS = 30 * 60_000L
    }
}
