package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetDoctorAlertsUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetDoctorProfileUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.LogoutDoctorUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.UpdateDoctorPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DoctorProfileViewModel @Inject constructor(
    private val getDoctorProfileUseCase: GetDoctorProfileUseCase,
    private val getDoctorAlertsUseCase: GetDoctorAlertsUseCase,
    private val updateDoctorPreferencesUseCase: UpdateDoctorPreferencesUseCase,
    private val logoutDoctorUseCase: LogoutDoctorUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoctorProfileUiState())
    val uiState: StateFlow<DoctorProfileUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, sessionExpired = false) }
            when (val result = getDoctorProfileUseCase()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, profile = result.data)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        sessionExpired = result.error == AppError.SessionExpired,
                        errorMessage = when (result.error) {
                            AppError.Network -> "Sin conexión a internet. Verifica tu red."
                            AppError.SessionExpired -> "Tu sesión expiró. Vuelve a iniciar sesión."
                            is AppError.Server -> result.error.message ?: "Error del servidor."
                            else -> "No se pudo cargar tu perfil."
                        },
                    )
                }
            }

            val alertsResult = getDoctorAlertsUseCase()
            if (alertsResult is AppResult.Success) {
                _uiState.update {
                    it.copy(unreadAlerts = alertsResult.data.count { alert -> alert.isUnread })
                }
            }
        }
    }

    fun toggleNotifyAlerts(enabled: Boolean) {
        val previous = _uiState.value.profile ?: return
        _uiState.update { it.copy(profile = previous.copy(notifyAlerts = enabled)) }
        viewModelScope.launch {
            when (val result = updateDoctorPreferencesUseCase(notifyAlerts = enabled)) {
                is AppResult.Success -> _uiState.update { it.copy(profile = result.data) }
                is AppResult.Failure -> _uiState.update { it.copy(profile = previous) }
            }
        }
    }

    fun toggleNotifyNewPatients(enabled: Boolean) {
        val previous = _uiState.value.profile ?: return
        _uiState.update { it.copy(profile = previous.copy(notifyNewPatients = enabled)) }
        viewModelScope.launch {
            when (val result = updateDoctorPreferencesUseCase(notifyNewPatients = enabled)) {
                is AppResult.Success -> _uiState.update { it.copy(profile = result.data) }
                is AppResult.Failure -> _uiState.update { it.copy(profile = previous) }
            }
        }
    }

    fun openAboutDialog() {
        _uiState.update { it.copy(showAboutDialog = true) }
    }

    fun dismissAboutDialog() {
        _uiState.update { it.copy(showAboutDialog = false) }
    }

    fun requestLogout() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun dismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun confirmLogout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true, showLogoutDialog = false) }
            logoutDoctorUseCase()
            _uiState.update { it.copy(isLoggingOut = false, loggedOut = true) }
        }
    }
}