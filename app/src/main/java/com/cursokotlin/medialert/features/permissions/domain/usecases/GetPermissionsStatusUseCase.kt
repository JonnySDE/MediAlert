package com.cursokotlin.medialert.features.permissions.domain.usecases

import com.cursokotlin.medialert.core.hardware.alarm.domain.repositories.AlarmRepository
import com.cursokotlin.medialert.core.hardware.flashlight.domain.repositories.FlashlightRepository
import com.cursokotlin.medialert.features.permissions.domain.entities.PermissionsStatus
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import javax.inject.Inject

class GetPermissionsStatusUseCase @Inject constructor(
    private val permissions: PermissionsRepository,
    private val alarms: AlarmRepository,
    private val flashlight: FlashlightRepository,
) {
    suspend operator fun invoke(): PermissionsStatus = PermissionsStatus(
        notificationsEnabled = permissions.areNotificationsEnabled(),
        exactAlarmsAllowed = alarms.canScheduleExactAlarms(),
        batteryUnrestricted = permissions.isBatteryUnrestricted(),
        flashlightAvailable = flashlight.isAvailable,
        flashlightEnabled = flashlight.isAvailable && permissions.isFlashlightEnabled(),
    )
}