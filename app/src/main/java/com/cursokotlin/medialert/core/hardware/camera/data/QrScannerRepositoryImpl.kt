package com.cursokotlin.medialert.core.hardware.camera.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScanEvent
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScannerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private val Context.cameraDataStore by preferencesDataStore(name = "camera_permission")

class QrScannerRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dataSource: CameraQrDataSource,
) : QrScannerRepository {

    private val deniedKey = booleanPreferencesKey("denied_once")

    override fun hasPermission(): Boolean = dataSource.hasPermission()
    override fun scan(): Flow<QrScanEvent> = dataSource.scan()
    override fun setTorch(enabled: Boolean) = dataSource.setTorch(enabled)

    override suspend fun wasPermissionDenied(): Boolean = context.cameraDataStore.data.first()[deniedKey] ?: false

    override suspend fun markPermissionDenied() {
        context.cameraDataStore.edit { it[deniedKey] = true }
    }
}
