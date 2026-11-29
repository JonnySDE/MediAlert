package com.cursokotlin.medialert.features.auth.presentation.viewmodels

enum class PasswordStrength { NONE, WEAK, MEDIUM, STRONG }

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val passwordStrength: PasswordStrength = PasswordStrength.NONE,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface RegisterEvent {
    data object Registered : RegisterEvent
}