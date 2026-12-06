package com.cursokotlin.medialert.features.permissions.data.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.features.permissions.data.datasource.local.PermissionsLocalDataSource
import com.cursokotlin.medialert.features.permissions.data.datasource.remote.api.PreferencesApi
import com.cursokotlin.medialert.features.permissions.data.datasource.remote.models.PreferencesRequestDto
import com.cursokotlin.medialert.features.permissions.data.datasource.system.PermissionsSystemDataSource
import com.cursokotlin.medialert.features.permissions.domain.repositories.PermissionsRepository
import javax.inject.Inject

class PermissionsRepositoryImpl @Inject constructor(
    private val system: PermissionsSystemDataSource,
    private val local: PermissionsLocalDataSource,
    private val api: PreferencesApi,
) : PermissionsRepository {

    override fun requiresRuntimeNotificationPermission(): Boolean =
        system.requiresRuntimeNotificationPermission()

    override fun areNotificationsEnabled(): Boolean = system.areNotificationsEnabled()

    override fun isBatteryUnrestricted(): Boolean = system.isBatteryUnrestricted()

    override suspend fun wasNotificationPermissionRequested(): Boolean =
        local.wasNotificationPermissionRequested()

    override suspend fun markNotificationPermissionRequested() =
        local.markNotificationPermissionRequested()

    override suspend fun isFlashlightEnabled(): Boolean = local.isFlashlightEnabled()

    // El celular es quien aplica la alerta al sonar una toma, así que primero se guarda aquí;
    // la sincronización con la cuenta puede fallar sin que se pierda la preferencia.
    override suspend fun setFlashlightEnabled(enabled: Boolean): AppResult<Unit> {
        local.setFlashlightEnabled(enabled)
        return safeApiCall { api.updatePreferences(PreferencesRequestDto(linterna = enabled)) }
    }

    override suspend fun isVibrationEnabled(): Boolean = local.isVibrationEnabled()

    override suspend fun setVibrationEnabled(enabled: Boolean): AppResult<Unit> {
        local.setVibrationEnabled(enabled)
        return safeApiCall { api.updatePreferences(PreferencesRequestDto(vibracion = enabled)) }
    }
}