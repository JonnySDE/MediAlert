package com.cursokotlin.medialert.features.auth.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.UserDto
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User

private const val ROL_PACIENTE = "PACIENTE"
private const val ROL_MEDICO = "MEDICO"

fun UserDto.toDomain(): User = User(
    id = id,
    name = nombre,
    email = email,
    role = rol.toRole(),
)

fun String.toRole(): Role = when (uppercase()) {
    ROL_PACIENTE -> Role.PATIENT
    ROL_MEDICO -> Role.DOCTOR
    else -> throw IllegalArgumentException("Rol desconocido: $this")
}

fun Role.toApi(): String = when (this) {
    Role.PATIENT -> ROL_PACIENTE
    Role.DOCTOR -> ROL_MEDICO
}
