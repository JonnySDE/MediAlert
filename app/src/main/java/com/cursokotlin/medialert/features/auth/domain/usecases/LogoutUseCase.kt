package com.cursokotlin.medialert.features.auth.domain.usecases

import com.cursokotlin.medialert.core.session.SessionCleaner
import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Cierra la sesión: primero cada feature borra lo suyo (alarmas, tomas guardadas, el registro del
 * celular para los avisos) y al final se avisa a la API y se borra la sesión.
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val cleaners: Set<@JvmSuppressWildcards SessionCleaner>,
) {
    suspend operator fun invoke() {
        cleaners.sortedBy { it.order }.forEach { cleaner ->
            // Si una limpieza falla, las demás siguen: la sesión siempre se cierra
            try {
                cleaner.clear()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Nada que mostrar al usuario
            }
        }
        authRepository.logout()
    }
}
