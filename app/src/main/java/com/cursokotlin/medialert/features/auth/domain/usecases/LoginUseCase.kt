package com.cursokotlin.medialert.features.auth.domain.usecases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User
import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        expectedRole: Role,
    ): AppResult<User> {
        val result = authRepository.login(email.trim(), password, expectedRole)
        if (result is AppResult.Success && result.data.role != expectedRole) {
            authRepository.logout()
            return AppResult.Failure(AppError.RoleMismatch)
        }
        return result
    }
}