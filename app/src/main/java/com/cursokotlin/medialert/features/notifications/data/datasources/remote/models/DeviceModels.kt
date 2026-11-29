package com.cursokotlin.medialert.features.notifications.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class DeviceRequestDto(
    val fcmToken: String,
)
