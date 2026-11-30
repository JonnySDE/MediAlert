package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetDoctorPatientsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DoctorHomeViewModel @Inject constructor(
    private val getDoctorPatientsUseCase: GetDoctorPatientsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorHomeUiState())
    val uiState: StateFlow<DoctorHomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, sessionExpired = false) }
            when (val result = getDoctorPatientsUseCase()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, patients = result.data)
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

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}

private fun AppError.toUiMessage(): String = when (this) {
    AppError.Network -> "Sin conexión a internet. Verifica tu red."
    AppError.SessionExpired -> "Tu sesión expiró. Vuelve a iniciar sesión."
    AppError.Forbidden, AppError.RoleMismatch -> "No tienes permiso para ver esta información."
    is AppError.Server -> message ?: "Error del servidor."
    else -> "Ocurrió un error inesperado."
}