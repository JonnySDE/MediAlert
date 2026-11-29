package com.cursokotlin.medialert.features.reminder.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.hardware.flashlight.domain.repositories.FlashlightRepository
import com.cursokotlin.medialert.core.hardware.vibration.domain.repositories.VibrationRepository
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeVibration : VibrationRepository {
    var vibrating = false
    override fun isAvailable() = true
    override fun start(): Boolean {
        vibrating = true
        return true
    }
    override fun stop() {
        vibrating = false
    }
}

private class FakeFlashlight(override val isAvailable: Boolean = true) : FlashlightRepository {
    var blinks = 0
    var on = false
    override suspend fun blink(durationMs: Long): Boolean {
        blinks++
        on = true
        try {
            delay(durationMs)
        } finally {
            on = false
        }
        return true
    }
}

private class FakePermissions(private val flashlightEnabled: Boolean) : PermissionsRepository {
    override fun requiresRuntimeNotificationPermission() = true
    override fun areNotificationsEnabled() = true
    override fun isBatteryUnrestricted() = true
    override suspend fun wasNotificationPermissionRequested() = false
    override suspend fun markNotificationPermissionRequested() = Unit
    override suspend fun isFlashlightEnabled() = flashlightEnabled
    override suspend fun setFlashlightEnabled(enabled: Boolean): AppResult<Unit> = AppResult.Success(Unit)
}

@OptIn(ExperimentalCoroutinesApi::class)
class PlayDoseAlertUseCaseTest {

    private val vibration = FakeVibration()

    @Test
    fun `con alerta de linterna vibra y parpadea hasta que se cancela`() = runTest {
        val flashlight = FakeFlashlight()
        val alert = launch { PlayDoseAlertUseCase(vibration, flashlight, FakePermissions(true))() }

        advanceTimeBy(2_100)
        assertTrue(vibration.vibrating)
        assertEquals(3, flashlight.blinks)

        alert.cancel()
        runCurrent()
        assertFalse(vibration.vibrating)
        assertFalse(flashlight.on)
    }

    @Test
    fun `sin alerta de linterna solo vibra`() = runTest {
        val flashlight = FakeFlashlight()
        val alert = launch { PlayDoseAlertUseCase(vibration, flashlight, FakePermissions(false))() }

        advanceTimeBy(2_000)
        assertTrue(vibration.vibrating)
        assertEquals(0, flashlight.blinks)
        alert.cancel()
    }

    @Test
    fun `si el celular no tiene flash igual vibra`() = runTest {
        val flashlight = FakeFlashlight(isAvailable = false)
        val alert = launch { PlayDoseAlertUseCase(vibration, flashlight, FakePermissions(true))() }

        advanceTimeBy(2_000)
        assertTrue(vibration.vibrating)
        assertEquals(0, flashlight.blinks)

        alert.cancel()
        runCurrent()
        assertFalse(vibration.vibrating)
    }
}
