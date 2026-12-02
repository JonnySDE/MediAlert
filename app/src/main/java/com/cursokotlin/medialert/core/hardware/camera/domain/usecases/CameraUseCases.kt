package com.cursokotlin.medialert.core.hardware.camera.domain.usecases

import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScanEvent
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScannerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class HasCameraPermissionUseCase @Inject constructor(private val scanner: QrScannerRepository) {
    operator fun invoke(): Boolean = scanner.hasPermission()
}

/** Lee códigos QR mientras se escuche el Flow; al cancelarlo se libera la cámara. */
class ScanQrUseCase @Inject constructor(private val scanner: QrScannerRepository) {
    operator fun invoke(): Flow<QrScanEvent> = scanner.scan()
}

class SetScannerTorchUseCase @Inject constructor(private val scanner: QrScannerRepository) {
    operator fun invoke(enabled: Boolean) = scanner.setTorch(enabled)
}

enum class CameraPermissionResult {
    GRANTED,

    /** Se puede volver a preguntar. */
    DENIED,

    /** Android ya no muestra el diálogo: solo se activa desde Ajustes. */
    DENIED_PERMANENTLY,
}

/**
 * Interpreta la respuesta al permiso de cámara. Android no dice si el rechazo es permanente:
 * se deduce porque deja de recomendar una explicación después de un rechazo anterior.
 */
class ResolveCameraPermissionUseCase @Inject constructor(private val scanner: QrScannerRepository) {
    suspend operator fun invoke(
        granted: Boolean,
        rationaleBefore: Boolean,
        rationaleAfter: Boolean,
    ): CameraPermissionResult {
        if (granted) return CameraPermissionResult.GRANTED
        if (rationaleAfter) {
            scanner.markPermissionDenied()
            return CameraPermissionResult.DENIED
        }
        // Cerrar el diálogo sin responder no cuenta como rechazo: se puede volver a pedir
        val deniedBefore = rationaleBefore || scanner.wasPermissionDenied()
        return if (deniedBefore) CameraPermissionResult.DENIED_PERMANENTLY else CameraPermissionResult.DENIED
    }
}
