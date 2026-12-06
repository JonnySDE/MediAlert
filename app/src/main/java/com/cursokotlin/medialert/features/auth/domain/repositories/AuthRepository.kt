package com.cursokotlin.medialert.features.auth.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User

/** Datos guardados de quien inició sesión. Sirven sin internet. */
data class SessionUser(val name: String, val email: String, val role: Role)

interface AuthRepository {

    suspend fun login(email: String, password: String, role: Role): AppResult<User>
    /** Avisa a la API y borra la sesión del celular. Si no hay internet, la sesión se borra igual. */
    suspend fun logout()

    /** Quién inició sesión en este celular; null si no hay sesión. */
    suspend fun currentUser(): SessionUser?
    suspend fun register(name: String, email: String, password: String): AppResult<User>
}
