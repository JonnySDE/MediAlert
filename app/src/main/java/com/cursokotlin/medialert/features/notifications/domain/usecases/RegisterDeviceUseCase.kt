package com.cursokotlin.medialert.features.notifications.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.notifications.domain.repositories.DeviceRepository
import javax.inject.Inject

/** Se llama después de iniciar sesión, para que la API sepa a qué celular enviar los avisos. */
class RegisterDeviceUseCase @Inject constructor(
    private val repository: DeviceRepository,
) {
    suspend operator fun invoke(): AppResult<Unit> = repository.register()
}
