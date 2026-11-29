package com.cursokotlin.medialert.features.auth.data.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.core.session.SessionStorage
import com.cursokotlin.medialert.features.auth.data.datasources.remote.api.AuthApi
import com.cursokotlin.medialert.features.auth.data.datasources.remote.mapper.toApi
import com.cursokotlin.medialert.features.auth.data.datasources.remote.mapper.toDomain
import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.LoginRequestDto
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User
import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject
import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.RegisterRequestDto

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionStorage: SessionStorage,
) : AuthRepository {

    override suspend fun login(email: String, password: String, role: Role): AppResult<User> =
        safeApiCall {
            val response = api.login(LoginRequestDto(email, password, role.toApi()))
            val user = response.usuario.toDomain()
            sessionStorage.save(response.accessToken, response.refreshToken, user.role)
            user
        }

    override suspend fun logout() = sessionStorage.clear()

    override suspend fun register(name: String, email: String, password: String): AppResult<User> =
        safeApiCall {
            val response = api.register(RegisterRequestDto(name, email, password))
            val user = response.usuario.toDomain()
            sessionStorage.save(response.accessToken, response.refreshToken, user.role)
            user
        }
}
