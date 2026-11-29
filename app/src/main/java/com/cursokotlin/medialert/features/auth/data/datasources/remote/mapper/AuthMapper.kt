package com.cursokotlin.medialert.features.auth.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.UserDto
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    role = when (role.uppercase()) {
        "PATIENT" -> Role.PATIENT
        "DOCTOR" -> Role.DOCTOR
        else -> throw IllegalArgumentException("Rol desconocido: $role")
    },
)