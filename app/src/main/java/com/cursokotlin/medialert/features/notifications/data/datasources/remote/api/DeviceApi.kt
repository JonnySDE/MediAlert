package com.cursokotlin.medialert.features.notifications.data.datasources.remote.api

import com.cursokotlin.medialert.features.notifications.data.datasources.remote.models.DeviceRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path

interface DeviceApi {
    // Registra o actualiza el token de Firebase de este celular para el usuario de la sesión
    @PUT("me/devices/{installationId}")
    suspend fun register(
        @Path("installationId") installationId: String,
        @Body body: DeviceRequestDto,
    )

    // Quita este celular: deja de recibir avisos de esa cuenta
    @DELETE("me/devices/{installationId}")
    suspend fun unregister(@Path("installationId") installationId: String)
}
