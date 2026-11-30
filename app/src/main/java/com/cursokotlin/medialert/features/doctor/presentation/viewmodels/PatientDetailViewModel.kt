package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.navigation.Route
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.usescases.CancelPrescriptionUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetPatientDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PatientDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPatientDetailUseCase: GetPatientDetailUseCase,
    private val cancelPrescriptionUseCase: CancelPrescriptionUseCase,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Route.PatientDetail>()
    val patientId: String = route.patientId

    private val _uiState = MutableStateFlow(PatientDetailUiState())
    val uiState: StateFlow<PatientDetailUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, sessionExpired = false) }
            when (val result = getPatientDetailUseCase(patientId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, patient = result.data)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionExpired = result.error == AppError.SessionExpired,
                        errorMessage = result.error.toMessage(),
                    )
                }
            }
        }
    }

    fun requestCancelPrescription(prescription: PrescriptionSummary) {
        _uiState.update { it.copy(prescriptionToCancel = prescription, actionMessage = null) }
    }

    fun dismissCancelDialog() {
        _uiState.update { it.copy(prescriptionToCancel = null) }
    }

    fun confirmCancelPrescription() {
        val target = _uiState.value.prescriptionToCancel ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, prescriptionToCancel = null) }
            when (val result = cancelPrescriptionUseCase(target.id)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(isCancelling = false, actionMessage = "Receta cancelada correctamente.")
                    }
                    refresh()
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isCancelling = false,
                        sessionExpired = result.error == AppError.SessionExpired,
                        actionMessage = result.error.toMessage(),
                    )
                }
            }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }
}

private fun AppError.toMessage(): String = when (this) {
    AppError.Network -> "Sin conexión a internet. Verifica tu red."
    AppError.SessionExpired -> "Tu sesión expiró. Vuelve a iniciar sesión."
    AppError.Forbidden, AppError.RoleMismatch -> "No tienes permiso para realizar esta acción."
    is AppError.Server -> message ?: "Error del servidor."
    else -> "Ocurrió un error inesperado."
}