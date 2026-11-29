package com.cursokotlin.medialert.features.auth.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.auth.domain.entities.User
import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(name: String, email: String, password: String): AppResult<User> =
        authRepository.register(
            name = name.trim().replace(Regex("\\s+"), " "),
            email = email.trim(),
            password = password,
        )
}