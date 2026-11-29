package com.cursokotlin.medialert.features.permissions.presentation.viewmodels

data class PermissionsUiState(
    val notificationsEnabled: Boolean = false,
    val exactAlarmsAllowed: Boolean = false,
    val batteryUnrestricted: Boolean = false,
    val flashlightAvailable: Boolean = true,
    val flashlightEnabled: Boolean = false,
    val message: String? = null,
) {
    private val flashlightReady get() = flashlightAvailable && flashlightEnabled

    val readyCount: Int
        get() = listOf(notificationsEnabled, exactAlarmsAllowed, batteryUnrestricted, flashlightReady).count { it }

    // Si el celular no tiene flash, esa tarjeta no cuenta
    val totalCount: Int get() = if (flashlightAvailable) 4 else 3
}

/** Acciones que la pantalla ejecuta porque necesitan una Activity o abrir Ajustes. */
sealed interface PermissionsEvent {
    data object RequestNotificationPermission : PermissionsEvent
    data object OpenNotificationSettings : PermissionsEvent
    data object OpenExactAlarmSettings : PermissionsEvent
    data object OpenBatterySettings : PermissionsEvent
}