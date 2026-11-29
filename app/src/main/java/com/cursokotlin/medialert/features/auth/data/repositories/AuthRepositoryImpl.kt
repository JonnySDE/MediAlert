package com.cursokotlin.medialert.features.auth.data.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.core.session.SessionStorage
import com.cursokotlin.medialert.features.auth.data.datasources.remote.api.AuthApi
import com.cursokotlin.medialert.features.auth.data.datasources.remote.mapper.toDomain
import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.LoginRequestDto
import com.cursokotlin.medialert.features.auth.domain.entities.User
import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionStorage: SessionStorage,
) : AuthRepository {

    override suspend fun login(email: String, password: String): AppResult<User> =
        safeApiCall {
            val response = api.login(LoginRequestDto(email, password))
            val user = response.user.toDomain()
            sessionStorage.save(response.token, user.role)
            user
        }

    override suspend fun logout() = sessionStorage.clear()
}