package com.cursokotlin.medialert.core.hardware.vibration.domain.repositories

/** Vibración del celular para el recordatorio de toma. */
interface VibrationRepository {
    fun isAvailable(): Boolean

    /** Vibra con un patrón que se repite hasta llamar stop(). Devuelve false si no hay vibrador. */
    fun start(): Boolean

    fun stop()
}
