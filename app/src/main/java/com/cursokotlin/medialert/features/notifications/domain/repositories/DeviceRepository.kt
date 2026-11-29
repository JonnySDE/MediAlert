package com.cursokotlin.medialert.features.notifications.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult

interface DeviceRepository {
    suspend fun register(): AppResult<Unit>
    suspend fun unregister(): AppResult<Unit>
}
