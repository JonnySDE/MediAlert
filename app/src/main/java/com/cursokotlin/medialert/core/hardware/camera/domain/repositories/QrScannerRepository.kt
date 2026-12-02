package com.cursokotlin.medialert.core.hardware.camera.domain.repositories

import kotlinx.coroutines.flow.Flow

/** Imagen en vivo de la cámara. Solo core/hardware/camera sabe cómo dibujarla. */
interface CameraPreview

sealed interface QrScanEvent {
    /** La cámara ya está abierta y se puede mostrar. */
    data class Ready(val preview: CameraPreview, val hasTorch: Boolean) : QrScanEvent

    /** Texto de un código QR frente a la cámara. */
    data class CodeRead(val text: String) : QrScanEvent

    /** El celular no tiene cámara o no se pudo abrir. */
    data object Unavailable : QrScanEvent
}

interface QrScannerRepository {
    fun hasPermission(): Boolean

    /** Abre la cámara mientras alguien escuche este Flow y la libera al cancelarlo. */
    fun scan(): Flow<QrScanEvent>

    /** Linterna para leer el código con poca luz. Se apaga sola al cerrar la cámara. */
    fun setTorch(enabled: Boolean)

    /** El usuario ya rechazó el permiso de cámara alguna vez. */
    suspend fun wasPermissionDenied(): Boolean
    suspend fun markPermissionDenied()
}
