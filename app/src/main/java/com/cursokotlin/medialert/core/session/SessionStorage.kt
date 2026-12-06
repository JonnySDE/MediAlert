package com.cursokotlin.medialert.core.session

import com.cursokotlin.medialert.features.auth.domain.entities.Role

interface SessionStorage {
    suspend fun save(accessToken: String, refreshToken: String, role: Role)
    suspend fun getToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun getRole(): Role?

    /** Nombre y correo de quien inició sesión, para el saludo y Mi perfil sin internet. */
    suspend fun saveUser(name: String, email: String)
    suspend fun getUserName(): String?
    suspend fun getUserEmail(): String?
    suspend fun clear()
}
