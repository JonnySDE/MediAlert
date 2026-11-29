package com.cursokotlin.medialert.core.hardware.vibration.data

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Único lugar de la app que usa el vibrador de Android. */
@Singleton
class VibratorDataSource @Inject constructor(
    @ApplicationContext context: Context,
) {

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    fun hasVibrator(): Boolean = vibrator?.hasVibrator() == true

    /** pattern: pausa, vibra, pausa, vibra... en milisegundos. repeatFrom = -1 para no repetir. */
    fun vibrate(pattern: LongArray, repeatFrom: Int) {
        val vibrator = vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, repeatFrom))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, repeatFrom)
        }
    }

    fun cancel() {
        vibrator?.cancel()
    }
}
