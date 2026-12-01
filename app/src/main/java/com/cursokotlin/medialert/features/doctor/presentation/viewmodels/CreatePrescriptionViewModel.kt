package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.navigation.Route
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.SignatureMethod
import com.cursokotlin.medialert.features.doctor.domain.usescases.CreatePrescriptionUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.VerifyDoctorPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreatePrescriptionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createPrescriptionUseCase: CreatePrescriptionUseCase,
    private val verifyDoctorPasswordUseCase: VerifyDoctorPasswordUseCase,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.CreatePrescription>()
    private val patientId: String = route.patientId

    private val _uiState = MutableStateFlow(
        CreatePrescriptionUiState(patientName = route.patientName)
    )
    val uiState: StateFlow<CreatePrescriptionUiState> = _uiState.asStateFlow()

    fun onMedicationChange(value: String) {
        if (value.length <= 120) _uiState.update { it.copy(medication = value, formError = null) }
    }

    fun onDoseChange(value: String) {
        if (value.length <= 120) _uiState.update { it.copy(dose = value, formError = null) }
    }

    fun onIntervalSelected(hours: Int) {
        _uiState.update { it.copy(intervalHours = hours, formError = null) }
    }

    fun onDurationChange(delta: Int) {
        _uiState.update { state ->
            val next = (state.durationDays + delta).coerceIn(1, 30)
            state.copy(durationDays = next, formError = null)
        }
    }

    fun onInstructionsChange(value: String) {
        if (value.length <= 500) _uiState.update { it.copy(instructions = value, formError = null) }
    }

    fun proceedToSign() {
        val s = _uiState.value
        val error = when {
            s.medication.isBlank() -> "Escribe el nombre del medicamento."
            s.dose.isBlank() -> "Escribe la dosis por toma."
            else -> null
        }
        if (error != null) {
            _uiState.update { it.copy(formError = error) }
            return
        }
        _uiState.update {
            it.copy(
                step = CreatePrescriptionStep.SIGN,
                formError = null,
                signError = null,
            )
        }
    }

    fun backToForm() {
        _uiState.update {
            it.copy(
                step = CreatePrescriptionStep.FORM,
                signError = null,
                showPasswordDialog = false,
            )
        }
    }

    fun onBiometricError(message: String) {
        _uiState.update { it.copy(signError = message) }
    }

    fun onBiometricSuccess() {
        submitPrescription(SignatureMethod.FINGERPRINT)
    }

    fun openPasswordDialog() {
        _uiState.update {
            it.copy(
                showPasswordDialog = true,
                doctorPassword = "",
                passwordError = null,
                signError = null,
            )
        }
    }

    fun dismissPasswordDialog() {
        _uiState.update { it.copy(showPasswordDialog = false, passwordError = null) }
    }

    fun onDoctorEmailChange(value: String) {
        _uiState.update { it.copy(doctorEmail = value, passwordError = null) }
    }

    fun onDoctorPasswordChange(value: String) {
        _uiState.update { it.copy(doctorPassword = value, passwordError = null) }
    }

    fun confirmWithPassword() {
        val s = _uiState.value
        if (s.doctorEmail.isBlank()) {
            _uiState.update { it.copy(passwordError = "Ingresa el correo de tu cuenta.") }
            return
        }
        if (s.doctorPassword.isBlank()) {
            _uiState.update { it.copy(passwordError = "Ingresa tu contraseña.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingPassword = true, passwordError = null) }
            when (val result = verifyDoctorPasswordUseCase(s.doctorEmail, s.doctorPassword)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isVerifyingPassword = false, showPasswordDialog = false) }
                    submitPrescription(SignatureMethod.PASSWORD)
                }
                is AppResult.Failure -> {
                    val msg = when (result.error) {
                        AppError.Network -> "Sin conexión a internet."
                        AppError.SessionExpired -> "Correo o contraseña incorrectos."
                        is AppError.Server -> result.error.message ?: "Contraseña incorrecta."
                        else -> "No se pudo verificar tu contraseña."
                    }
                    _uiState.update { it.copy(isVerifyingPassword = false, passwordError = msg) }
                }
            }
        }
    }

    private fun submitPrescription(method: SignatureMethod) {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, signError = null, sessionExpired = false) }
            val payload = NewPrescription(
                medication = s.medication,
                dose = s.dose,
                intervalHours = s.intervalHours,
                durationDays = s.durationDays,
                instructions = s.instructions.takeIf { it.isNotBlank() },
                signatureMethod = method,
            )
            when (val result = createPrescriptionUseCase(patientId, payload)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, createdSuccessfully = true)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        sessionExpired = result.error == AppError.SessionExpired,
                        signError = when (result.error) {
                            AppError.Network -> "Sin conexión a internet. Verifica tu red."
                            AppError.SessionExpired -> "Tu sesión expiró. Vuelve a iniciar sesión."
                            AppError.Forbidden, AppError.RoleMismatch -> "No tienes permiso para emitir esta receta."
                            is AppError.Server -> result.error.message ?: "No se pudo emitir la receta."
                            else -> "Ocurrió un error al emitir la receta."
                        },
                    )
                }
            }
        }
    }
}