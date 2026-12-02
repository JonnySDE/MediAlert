package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetDoctorAlertsUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.MarkAlertAsReadUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DoctorAlertsViewModel @Inject constructor(
    private val getDoctorAlertsUseCase: GetDoctorAlertsUseCase,
    private val markAlertAsReadUseCase: MarkAlertAsReadUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorAlertsUiState())
    val uiState: StateFlow<DoctorAlertsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, sessionExpired = false) }
            when (val result = getDoctorAlertsUseCase()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, alerts = result.data)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionExpired = result.error == AppError.SessionExpired,
                        errorMessage = result.error.toAlertMessage(),
                    )
                }
            }
        }
    }

    fun selectTab(tab: AlertFilterTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun markAsRead(alertId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(markingAlertId = alertId, actionMessage = null) }
            when (val result = markAlertAsReadUseCase(alertId)) {
                is AppResult.Success -> {
                    val updated = result.data
                    _uiState.update { state ->
                        state.copy(
                            markingAlertId = null,
                            alerts = state.alerts.map { if (it.id == updated.id) updated else it },
                            actionMessage = "Alerta marcada como leída.",
                        )
                    }
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        markingAlertId = null,
                        sessionExpired = result.error == AppError.SessionExpired,
                        actionMessage = result.error.toAlertMessage(),
                    )
                }
            }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }
}

private fun AppError.toAlertMessage(): String = when (this) {
    AppError.Network -> "Sin conexión a internet. Verifica tu red."
    AppError.SessionExpired -> "Tu sesión expiró. Vuelve a iniciar sesión."
    AppError.Forbidden, AppError.RoleMismatch -> "No tienes permiso para ver estas alertas."
    is AppError.Server -> message ?: "Error del servidor."
    else -> "Ocurrió un error inesperado."
}