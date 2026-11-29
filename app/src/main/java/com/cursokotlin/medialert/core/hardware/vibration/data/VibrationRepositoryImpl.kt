package com.cursokotlin.medialert.core.hardware.vibration.data

import com.cursokotlin.medialert.core.hardware.vibration.domain.repositories.VibrationRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VibrationRepositoryImpl @Inject constructor(
    private val vibrator: VibratorDataSource,
) : VibrationRepository {

    override fun isAvailable(): Boolean = vibrator.hasVibrator()

    override fun start(): Boolean {
        if (!vibrator.hasVibrator()) return false
        vibrator.vibrate(PATTERN, REPEAT_FROM_START)
        return true
    }

    override fun stop() = vibrator.cancel()

    private companion object {
        // Patrón propio de MediAlert: tres vibraciones largas, pausa y se repite
        val PATTERN = longArrayOf(0, 700, 300, 700, 300, 700, 1200)
        const val REPEAT_FROM_START = 0
    }
}
