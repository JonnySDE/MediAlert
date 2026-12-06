package com.cursokotlin.medialert.features.permissions.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult

interface PermissionsRepository {
    fun requiresRuntimeNotificationPermission(): Boolean
    fun areNotificationsEnabled(): Boolean
    fun isBatteryUnrestricted(): Boolean
    suspend fun wasNotificationPermissionRequested(): Boolean
    suspend fun markNotificationPermissionRequested()
    suspend fun isFlashlightEnabled(): Boolean

    /** Guarda en el celular y sincroniza con la cuenta; el resultado es el de la sincronización. */
    suspend fun setFlashlightEnabled(enabled: Boolean): AppResult<Unit>

    /** Vibrar al sonar una toma. Activada por defecto. */
    suspend fun isVibrationEnabled(): Boolean
    suspend fun setVibrationEnabled(enabled: Boolean): AppResult<Unit>
}