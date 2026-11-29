package com.cursokotlin.medialert.features.reminder.domain.usecases

import com.cursokotlin.medialert.core.hardware.flashlight.domain.repositories.FlashlightRepository
import com.cursokotlin.medialert.core.hardware.vibration.domain.repositories.VibrationRepository
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import javax.inject.Inject

/**
 * Alerta física al sonar una toma: vibra con el patrón de MediAlert y, si el paciente activó
 * "Alerta con linterna" en Permisos, hace parpadear el flash.
 *
 * Suena hasta que se cancela la corrutina que lo llama (al responder Tomar, Posponer u Omitir,
 * o al salir de la pantalla). Al cancelarse apaga la vibración y la linterna: así se libera el hardware.
 */
class PlayDoseAlertUseCase @Inject constructor(
    private val vibration: VibrationRepository,
    private val flashlight: FlashlightRepository,
    private val permissions: PermissionsRepository,
) {
    suspend operator fun invoke() {
        val useFlashlight = flashlight.isAvailable && permissions.isFlashlightEnabled()
        vibration.start()
        try {
            if (useFlashlight) blinkUntilCancelled()
            // Sin linterna (o si el flash dejó de responder) sigue vibrando hasta que se cancele
            awaitCancellation()
        } finally {
            vibration.stop()
        }
    }

    private suspend fun blinkUntilCancelled() {
        while (currentCoroutineContext().isActive) {
            // blink() apaga el flash al terminar, incluso si se cancela a la mitad
            if (!flashlight.blink(FLASH_ON_MS)) return
            delay(FLASH_OFF_MS)
        }
    }

    private companion object {
        const val FLASH_ON_MS = 500L
        const val FLASH_OFF_MS = 500L
    }
}
