package com.cursokotlin.medialert.features.profile.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.auth.domain.usecases.GetSessionUserUseCase
import com.cursokotlin.medialert.features.auth.domain.usecases.LogoutUseCase
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.initials
import com.cursokotlin.medialert.features.permissions.domain.usecases.GetAlertPreferencesUseCase
import com.cursokotlin.medialert.features.permissions.domain.usecases.SetFlashlightAlertUseCase
import com.cursokotlin.medialert.features.permissions.domain.usecases.SetVibrationAlertUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientProfileUiState(
    val name: String = "",
    val email: String = "",
    val initials: String = "",
    val vibration: Boolean = true,
    val flashlight: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val isLoggingOut: Boolean = false,
    /** true cuando ya se cerró la sesión y hay que ir al inicio de sesión. */
    val loggedOut: Boolean = false,
    /** Aviso corto, por ejemplo si la preferencia no se pudo guardar en la cuenta. */
    val message: String? = null,
)

@HiltViewModel
class PatientProfileViewModel @Inject constructor(
    private val getSessionUser: GetSessionUserUseCase,
    private val getAlertPreferences: GetAlertPreferencesUseCase,
    private val setVibrationAlert: SetVibrationAlertUseCase,
    private val setFlashlightAlert: SetFlashlightAlertUseCase,
    private val logout: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PatientProfileUiState())
    val uiState: StateFlow<PatientProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val user = getSessionUser()
            val preferences = getAlertPreferences()
            _uiState.update {
                it.copy(
                    name = user?.name.orEmpty(),
                    email = user?.email.orEmpty(),
                    initials = initials(user?.name.orEmpty()),
                    vibration = preferences.vibration,
                    flashlight = preferences.flashlight,
                )
            }
        }
    }

    fun onVibrationToggle(enabled: Boolean) {
        _uiState.update { it.copy(vibration = enabled) }
        viewModelScope.launch { warnIfNotSynced(setVibrationAlert(enabled)) }
    }

    fun onFlashlightToggle(enabled: Boolean) {
        _uiState.update { it.copy(flashlight = enabled) }
        viewModelScope.launch { warnIfNotSynced(setFlashlightAlert(enabled)) }
    }

    // El cambio ya quedó guardado en el celular; solo falló guardarlo en la cuenta
    private fun warnIfNotSynced(result: AppResult<Unit>) {
        if (result is AppResult.Failure) {
            _uiState.update { it.copy(message = "Guardado en este celular. Se sincronizará con tu cuenta después.") }
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }

    fun onLogoutClick() = _uiState.update { it.copy(showLogoutDialog = true) }

    fun onDismissLogout() = _uiState.update { it.copy(showLogoutDialog = false) }

    fun onConfirmLogout() {
        if (_uiState.value.isLoggingOut) return
        _uiState.update { it.copy(showLogoutDialog = false, isLoggingOut = true) }
        viewModelScope.launch {
            logout()
            _uiState.update { it.copy(isLoggingOut = false, loggedOut = true) }
        }
    }
}
