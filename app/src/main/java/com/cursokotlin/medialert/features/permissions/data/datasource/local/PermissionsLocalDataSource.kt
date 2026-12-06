package com.cursokotlin.medialert.features.permissions.data.datasource.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.permissionsDataStore by preferencesDataStore(name = "permissions")

@Singleton
class PermissionsLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val flashlightKey = booleanPreferencesKey("flashlight_alert")
    private val vibrationKey = booleanPreferencesKey("vibration_alert")
    private val notificationRequestedKey = booleanPreferencesKey("notification_permission_requested")

    suspend fun isFlashlightEnabled(): Boolean =
        context.permissionsDataStore.data.first()[flashlightKey] ?: false

    suspend fun setFlashlightEnabled(enabled: Boolean) {
        context.permissionsDataStore.edit { it[flashlightKey] = enabled }
    }

    suspend fun isVibrationEnabled(): Boolean =
        context.permissionsDataStore.data.first()[vibrationKey] ?: true

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.permissionsDataStore.edit { it[vibrationKey] = enabled }
    }

    suspend fun wasNotificationPermissionRequested(): Boolean =
        context.permissionsDataStore.data.first()[notificationRequestedKey] ?: false

    suspend fun markNotificationPermissionRequested() {
        context.permissionsDataStore.edit { it[notificationRequestedKey] = true }
    }
}