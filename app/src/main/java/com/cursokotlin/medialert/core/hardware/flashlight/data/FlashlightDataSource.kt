package com.cursokotlin.medialert.core.hardware.flashlight.data

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FlashlightDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    // setTorchMode no necesita el permiso de cámara
    private val torchCameraId: String? by lazy {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)) {
            null
        } else {
            runCatching {
                cameraManager.cameraIdList.firstOrNull { id ->
                    val characteristics = cameraManager.getCameraCharacteristics(id)
                    characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                            characteristics.get(CameraCharacteristics.LENS_FACING) ==
                            CameraCharacteristics.LENS_FACING_BACK
                }
            }.getOrNull()
        }
    }

    val isAvailable: Boolean get() = torchCameraId != null

    suspend fun blink(durationMs: Long): Boolean {
        val id = torchCameraId ?: return false
        return try {
            cameraManager.setTorchMode(id, true)
            delay(durationMs)
            true
        } catch (e: CameraAccessException) {
            false
        } catch (e: IllegalArgumentException) {
            false
        } finally {
            // Se apaga siempre: al terminar, al fallar o al cancelarse la corrutina
            runCatching { cameraManager.setTorchMode(id, false) }
        }
    }
}