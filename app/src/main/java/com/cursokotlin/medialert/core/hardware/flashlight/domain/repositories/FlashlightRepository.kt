package com.cursokotlin.medialert.core.hardware.flashlight.domain.repositories

interface FlashlightRepository {
    /** El celular tiene un flash trasero que se puede usar como linterna. */
    val isAvailable: Boolean

    /**
     * Enciende la linterna [durationMs] y la apaga siempre, incluso si se cancela la corrutina
     * (por ejemplo al salir de la pantalla). Devuelve false si no se pudo encender.
     */
    suspend fun blink(durationMs: Long): Boolean
}