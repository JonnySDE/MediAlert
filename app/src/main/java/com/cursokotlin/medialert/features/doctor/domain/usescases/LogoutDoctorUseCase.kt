package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.auth.domain.usecases.LogoutUseCase
import javax.inject.Inject

/**
 * Usa el mismo cierre de sesión del paciente: da de baja el celular para los avisos,
 * revoca el refreshToken en la API y borra la sesión guardada, para que al abrir la app
 * no vuelva a entrar como médico.
 */
class LogoutDoctorUseCase @Inject constructor(
    private val logout: LogoutUseCase,
) {
    suspend operator fun invoke(): AppResult<Unit> {
        logout()
        return AppResult.Success(Unit)
    }
}
