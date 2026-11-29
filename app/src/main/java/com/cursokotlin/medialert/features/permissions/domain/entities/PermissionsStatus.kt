package com.cursokotlin.medialert.features.permissions.domain.entities

data class PermissionsStatus(
    val notificationsEnabled: Boolean,
    val exactAlarmsAllowed: Boolean,
    val batteryUnrestricted: Boolean,
    val flashlightAvailable: Boolean,
    val flashlightEnabled: Boolean,
)