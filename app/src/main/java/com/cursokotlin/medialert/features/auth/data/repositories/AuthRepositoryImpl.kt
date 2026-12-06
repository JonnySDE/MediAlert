package com.cursokotlin.medialert.features.auth.data.repositories

import com.cursokotlin.medialert.features.auth.data.datasources.remote.models.LogoutRequestDto
import com.cursokotlin.medialert.features.auth.domain.repositories.SessionUser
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
            sessionStorage.saveUser(user.name, user.email)
            user
        }

    override suspend fun logout() {
        // La respuesta no importa: aunque falle, en este celular la sesión se cierra
        safeApiCall { api.logout(LogoutRequestDto(sessionStorage.getRefreshToken())) }
        sessionStorage.clear()
    }

    override suspend fun currentUser(): SessionUser? {
        val role = sessionStorage.getRole() ?: return null
        return SessionUser(
            name = sessionStorage.getUserName().orEmpty(),
            email = sessionStorage.getUserEmail().orEmpty(),
            role = role,
        )
    }

    override suspend fun register(name: String, email: String, password: String): AppResult<User> =
        safeApiCall {
            val response = api.register(RegisterRequestDto(name, email, password))
            val user = response.usuario.toDomain()
            sessionStorage.save(response.accessToken, response.refreshToken, user.role)
            sessionStorage.saveUser(user.name, user.email)
            user
        }
}
