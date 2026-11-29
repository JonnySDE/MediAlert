package com.cursokotlin.medialert.features.auth.presentation.viewmodels

import com.cursokotlin.medialert.features.auth.domain.entities.Role

data class LoginUiState(
    val selectedRole: Role = Role.PATIENT,
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface LoginEvent {
    data class LoggedIn(val role: Role) : LoginEvent
}