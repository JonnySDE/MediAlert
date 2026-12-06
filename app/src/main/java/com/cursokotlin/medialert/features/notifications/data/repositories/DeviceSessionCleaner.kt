package com.cursokotlin.medialert.features.notifications.data.repositories

import com.cursokotlin.medialert.core.session.SessionCleaner
import com.cursokotlin.medialert.features.notifications.domain.usecases.UnregisterDeviceUseCase
import javax.inject.Inject

/** Al cerrar sesión, la API deja de enviar avisos de esa cuenta a este celular. */
class DeviceSessionCleaner @Inject constructor(
    private val unregisterDevice: UnregisterDeviceUseCase,
) : SessionCleaner {

    // Necesita la sesión activa, por eso va antes de que se borre
    override val order = 1

    override suspend fun clear() {
        unregisterDevice()
    }
}
