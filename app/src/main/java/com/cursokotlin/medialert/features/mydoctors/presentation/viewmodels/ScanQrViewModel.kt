package com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.CameraPreview
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScanEvent
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.CameraPermissionResult
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.HasCameraPermissionUseCase
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.ResolveCameraPermissionUseCase
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.ScanQrUseCase
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.SetScannerTorchUseCase
import com.cursokotlin.medialert.features.mydoctors.domain.policies.LinkCode
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.LinkDoctorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class ScanStep {
    /** Todavía no se sabe si hay permiso. */
    CHECKING,

    /** Toca mostrar el diálogo de Android. */
    ASK_PERMISSION,
    WAITING_PERMISSION,
    DENIED,
    DENIED_PERMANENTLY,
    SCANNING,
}

data class ScanQrUiState(
    val step: ScanStep = ScanStep.CHECKING,
    val preview: CameraPreview? = null,
    val hasTorch: Boolean = false,
    val torchOn: Boolean = false,
    val isLinking: Boolean = false,
    /** Aviso mientras se sigue escaneando, por ejemplo un QR de otra aplicación. */
    val hint: String? = null,
    /** El escaneo se detuvo: hay que volver a intentarlo. */
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false,
)

@HiltViewModel
class ScanQrViewModel @Inject constructor(
    private val hasPermission: HasCameraPermissionUseCase,
    private val resolvePermission: ResolveCameraPermissionUseCase,
    private val scanQr: ScanQrUseCase,
    private val setTorch: SetScannerTorchUseCase,
    private val linkDoctor: LinkDoctorUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanQrUiState())
    val uiState: StateFlow<ScanQrUiState> = _uiState.asStateFlow()

    private val _linked = Channel<Unit>(Channel.CONFLATED)
    val linked = _linked.receiveAsFlow()

    private var visible = false
    private var scanJob: Job? = null

    /** La pantalla se ve: también al volver de Ajustes, donde pudo activarse el permiso. */
    fun onVisible() {
        visible = true
        when {
            hasPermission() -> startScanning()
            _uiState.value.step == ScanStep.CHECKING -> _uiState.update { it.copy(step = ScanStep.ASK_PERMISSION) }
            // El permiso se quitó desde Ajustes mientras se escaneaba
            _uiState.value.step == ScanStep.SCANNING -> _uiState.update { it.copy(step = ScanStep.DENIED) }
        }
    }

    /** Al salir o mandar la app al fondo se libera la cámara. */
    fun onHidden() {
        visible = false
        stopScanning()
    }

    fun onPermissionDialogShown() = _uiState.update { it.copy(step = ScanStep.WAITING_PERMISSION) }

    fun onPermissionResult(granted: Boolean, rationaleBefore: Boolean, rationaleAfter: Boolean) {
        viewModelScope.launch {
            when (resolvePermission(granted, rationaleBefore, rationaleAfter)) {
                CameraPermissionResult.GRANTED -> startScanning()
                CameraPermissionResult.DENIED -> _uiState.update { it.copy(step = ScanStep.DENIED) }
                CameraPermissionResult.DENIED_PERMANENTLY -> _uiState.update { it.copy(step = ScanStep.DENIED_PERMANENTLY) }
            }
        }
    }

    fun onToggleTorch() {
        val enabled = !_uiState.value.torchOn
        setTorch(enabled)
        _uiState.update { it.copy(torchOn = enabled) }
    }

    fun onRetry() {
        _uiState.update { it.copy(errorMessage = null) }
        startScanning()
    }

    private fun startScanning() {
        _uiState.update { it.copy(step = ScanStep.SCANNING) }
        val state = _uiState.value
        // Con un error en pantalla la cámara espera a que el usuario toque "Volver a escanear"
        if (!visible || scanJob?.isActive == true || state.isLinking || state.errorMessage != null) return
        scanJob = viewModelScope.launch {
            scanQr().collect { event ->
                when (event) {
                    is QrScanEvent.Ready -> _uiState.update { it.copy(preview = event.preview, hasTorch = event.hasTorch) }
                    is QrScanEvent.CodeRead -> onCodeRead(event.text)
                    QrScanEvent.Unavailable -> {
                        _uiState.update { it.copy(errorMessage = "No pudimos abrir la cámara. Escribe el código que te dicte tu médico.") }
                        stopScanning()
                    }
                }
            }
        }
    }

    private fun stopScanning() {
        scanJob?.cancel()
        scanJob = null
        _uiState.update { it.copy(preview = null, torchOn = false, hint = null) }
    }

    private fun onCodeRead(text: String) {
        if (_uiState.value.isLinking) return
        val code = LinkCode.fromQr(text)
        if (code == null) {
            _uiState.update { it.copy(hint = "Ese QR no es de MediAlert. Pide a tu médico el suyo.") }
            return
        }
        // Se deja de leer antes de llamar a la API: solo permite 5 códigos incorrectos cada 15 minutos
        _uiState.update { it.copy(isLinking = true) }
        stopScanning()
        viewModelScope.launch {
            when (val result = linkDoctor(code)) {
                is AppResult.Success -> _linked.send(Unit)
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLinking = false,
                        errorMessage = result.error.toMessage(),
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
        }
    }
}
