package com.cursokotlin.medialert.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.auth.domain.usecases.RegisterUseCase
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
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val registerDeviceUseCase: RegisterDeviceUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onNameChange(value: String) =
        _uiState.update { it.copy(name = value, nameError = null, errorMessage = null) }

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = null, errorMessage = null) }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(
            password = value,
            passwordStrength = evaluatePasswordStrength(value),
            passwordError = null,
            errorMessage = null,
        )
    }

    fun onTogglePasswordVisibility() =
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun onRegisterClick() {
        val current = _uiState.value
        if (current.isLoading) return

        val nameError = validateName(current.name)
        val emailError = validateEmail(current.email)
        val passwordError = validatePassword(current.password)
        if (nameError != null || emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = registerUseCase(current.name, current.email, current.password)) {
                is AppResult.Success -> {
                    // La API ya dejó la sesión abierta; falta registrar el celular para los avisos push
                    withTimeoutOrNull(DEVICE_TIMEOUT_MS) { registerDeviceUseCase() }
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(RegisterEvent.Registered)
                }
                is AppResult.Failure -> _uiState.update { it.withError(result.error) }
            }
        }
    }

    private fun RegisterUiState.withError(error: AppError): RegisterUiState = when (error) {
        AppError.EmailInUse -> copy(isLoading = false, emailError = error.toMessage())
        is AppError.Validation -> copy(
            isLoading = false,
            nameError = error.fields["nombre"],
            emailError = error.fields["email"],
            passwordError = error.fields["password"],
            // Si el servidor marcó un campo que no conocemos, se muestra un mensaje general
            errorMessage = if (error.fields.keys.any { it !in KNOWN_FIELDS }) error.toMessage() else null,
        )
        else -> copy(isLoading = false, errorMessage = error.toMessage())
    }

    // Mismas reglas que valida la API (RegistroEntrada)
    private fun validateName(name: String): String? {
        val clean = name.trim().replace(Regex("\\s+"), " ")
        return when {
            clean.isEmpty() -> "Escribe tu nombre completo"
            clean.length > MAX_NAME -> "Máximo $MAX_NAME caracteres"
            else -> null
        }
    }

    private fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Ingresa tu correo"
        !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Correo no válido"
        else -> null
    }

    private fun validatePassword(password: String): String? = when {
        password.length < MIN_PASSWORD -> "La contraseña debe tener al menos $MIN_PASSWORD caracteres"
        password.toByteArray().size > MAX_PASSWORD_BYTES -> "La contraseña es demasiado larga"
        else -> null
    }

    private companion object {
        const val DEVICE_TIMEOUT_MS = 5_000L
        const val MAX_NAME = 80
        const val MIN_PASSWORD = 8
        const val MAX_PASSWORD_BYTES = 72
        val KNOWN_FIELDS = setOf("nombre", "email", "password")
    }
}


internal fun evaluatePasswordStrength(password: String): PasswordStrength {
    if (password.isEmpty()) return PasswordStrength.NONE
    if (password.length < 8) return PasswordStrength.WEAK
    val classes = listOf(
        password.any { it.isLowerCase() },
        password.any { it.isUpperCase() },
        password.any { it.isDigit() },
        password.any { !it.isLetterOrDigit() },
    ).count { it }
    return when {
        classes >= 3 || (password.length >= 12 && classes >= 2) -> PasswordStrength.STRONG
        classes >= 2 -> PasswordStrength.MEDIUM
        else -> PasswordStrength.WEAK
    }
}