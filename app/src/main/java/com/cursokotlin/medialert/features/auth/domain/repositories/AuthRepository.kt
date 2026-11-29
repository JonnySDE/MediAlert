package com.cursokotlin.medialert.features.auth.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User

interface AuthRepository {

    suspend fun login(email: String, password: String, role: Role): AppResult<User>
    suspend fun logout()
    suspend fun register(name: String, email: String, password: String): AppResult<User>
}
