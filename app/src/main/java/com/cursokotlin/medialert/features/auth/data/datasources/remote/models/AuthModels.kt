package com.cursokotlin.medialert.features.auth.data.datasources.remote.models

import kotlinx.serialization.Serializable

// Los nombres de los campos son los mismos que usa la API (JSON en camelCase y en español).

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
    // "PACIENTE" o "MEDICO". Si no coincide con la cuenta, la API responde 403 ROL_INCORRECTO.
    val rol: String? = null,
)

@Serializable
data class UserDto(
    val id: String,
    val nombre: String,
    val email: String,
    val rol: String,
)

@Serializable
data class LoginResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val usuario: UserDto,
)

/** Revoca el refreshToken en la API. */
@Serializable
data class LogoutRequestDto(
    val refreshToken: String? = null,
)

@Serializable
data class RegisterRequestDto(
    val nombre: String,
    val email: String,
    val password: String,
)