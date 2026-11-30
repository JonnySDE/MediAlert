package com.cursokotlin.medialert.features.treatment.data.datasources.remote.api

import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.SyncResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface TreatmentApi {
    /**
     * Sin `desde` devuelve todas las recetas y tomas del paciente.
     * Con `desde` (la horaServidor anterior) solo lo que cambió desde entonces.
     */
    @GET("patient/sync")
    suspend fun sync(@Query("desde") since: String?): SyncResponseDto
}
