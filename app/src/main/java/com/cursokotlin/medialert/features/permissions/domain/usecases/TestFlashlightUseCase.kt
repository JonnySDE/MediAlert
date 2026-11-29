package com.cursokotlin.medialert.features.permissions.domain.usecases

import com.cursokotlin.medialert.core.hardware.flashlight.domain.repositories.FlashlightRepository
import javax.inject.Inject

/** Destello corto para que el usuario compruebe que la alerta con linterna funciona. */
class TestFlashlightUseCase @Inject constructor(
    private val flashlight: FlashlightRepository,
) {
    suspend operator fun invoke(): Boolean = flashlight.blink(BLINK_MS)

    private companion object {
        const val BLINK_MS = 700L
    }
}