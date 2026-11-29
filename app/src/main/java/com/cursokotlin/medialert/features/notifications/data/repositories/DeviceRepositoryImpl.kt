package com.cursokotlin.medialert.features.notifications.data.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.features.notifications.data.datasources.firebase.FirebasePushDataSource
import com.cursokotlin.medialert.features.notifications.data.datasources.remote.api.DeviceApi
import com.cursokotlin.medialert.features.notifications.data.datasources.remote.models.DeviceRequestDto
import com.cursokotlin.medialert.features.notifications.domain.repositories.DeviceRepository
import javax.inject.Inject

class DeviceRepositoryImpl @Inject constructor(
    private val api: DeviceApi,
    private val firebase: FirebasePushDataSource,
) : DeviceRepository {

    override suspend fun register(): AppResult<Unit> = safeApiCall {
        api.register(firebase.installationId(), DeviceRequestDto(firebase.token()))
    }

    override suspend fun unregister(): AppResult<Unit> = safeApiCall {
        api.unregister(firebase.installationId())
    }
}
