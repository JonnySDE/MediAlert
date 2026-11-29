package com.cursokotlin.medialert.features.notifications.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.notifications.domain.repositories.DeviceRepository
import javax.inject.Inject

/** Se llama al cerrar sesión, antes de borrar el token, para dejar de recibir avisos de esa cuenta. */
class UnregisterDeviceUseCase @Inject constructor(
    private val repository: DeviceRepository,
) {
    suspend operator fun invoke(): AppResult<Unit> = repository.unregister()
}
