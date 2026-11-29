package com.cursokotlin.medialert.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.usecases.LoginUseCase
import com.cursokotlin.medialert.features.notifications.domain.usecases.RegisterDeviceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerDeviceUseCase: RegisterDeviceUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onRoleSelected(role: Role) =
        _uiState.update { it.copy(selectedRole = role, errorMessage = null) }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null, errorMessage = null) }

    fun onTogglePasswordVisibility() =
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return

        val emailError = validateEmail(current.email)
        val passwordError = if (current.password.isEmpty()) "Ingresa tu contraseña" else null
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = loginUseCase(current.email, current.password, current.selectedRole)) {
                is AppResult.Success -> {
                    // Registra el celular para los avisos push. Si falla o tarda, no bloquea la entrada
                    withTimeoutOrNull(DEVICE_TIMEOUT_MS) { registerDeviceUseCase() }
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(LoginEvent.LoggedIn(result.data.role))
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.error.toMessage())
                }
            }
        }
    }

    private fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Ingresa tu correo"
        !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Correo no válido"
        else -> null
    }

    private companion object {
        const val DEVICE_TIMEOUT_MS = 5_000L
    }
}
