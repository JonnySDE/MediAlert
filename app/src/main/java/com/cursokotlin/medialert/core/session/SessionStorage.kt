package com.cursokotlin.medialert.core.session

import com.cursokotlin.medialert.features.auth.domain.entities.Role

interface SessionStorage {
    suspend fun save(accessToken: String, refreshToken: String, role: Role)
    suspend fun getToken(): String?
    suspend fun getRefreshToken(): String?
    suspend fun getRole(): Role?
    suspend fun clear()
}
