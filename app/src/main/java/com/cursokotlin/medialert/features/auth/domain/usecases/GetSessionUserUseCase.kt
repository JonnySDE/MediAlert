package com.cursokotlin.medialert.features.auth.domain.usecases

import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import com.cursokotlin.medialert.features.auth.domain.repositories.SessionUser
import javax.inject.Inject

/** Nombre y correo de quien inició sesión, para el saludo de Hoy y Mi perfil. */
class GetSessionUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): SessionUser? = authRepository.currentUser()
}
