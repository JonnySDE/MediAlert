package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.navigation.Route
import com.cursokotlin.medialert.features.doctor.domain.usescases.CancelPrescriptionUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetPrescriptionDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PrescriptionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPrescriptionDetailUseCase: GetPrescriptionDetailUseCase,
    private val cancelPrescriptionUseCase: CancelPrescriptionUseCase,
) : ViewModel() {

    private val prescriptionId: String = savedStateHandle.toRoute<Route.PrescriptionDetail>().prescriptionId

    private val _uiState = MutableStateFlow(PrescriptionDetailUiState())
    val uiState: StateFlow<PrescriptionDetailUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, sessionExpired = false) }
            when (val result = getPrescriptionDetailUseCase(prescriptionId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, detail = result.data)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionExpired = result.error == AppError.SessionExpired,
                        errorMessage = result.error.toUiMessage(),
                    )
                }
            }
        }
    }

    fun requestCancel() {
        _uiState.update { it.copy(showCancelDialog = true, actionMessage = null) }
    }

    fun dismissCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = false) }
    }

    fun confirmCancel() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, showCancelDialog = false) }
            when (val result = cancelPrescriptionUseCase(prescriptionId)) {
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
                        actionMessage = result.error.toUiMessage(),
                    )
                }
            }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }
}

private fun AppError.toUiMessage(): String = when (this) {
    AppError.Network -> "Sin conexión a internet. Verifica tu red."
    AppError.SessionExpired -> "Tu sesión expiró. Vuelve a iniciar sesión."
    AppError.Forbidden, AppError.RoleMismatch -> "No tienes permiso para ver esta receta."
    is AppError.Server -> message ?: "Error del servidor."
    else -> "Ocurrió un error inesperado."
}