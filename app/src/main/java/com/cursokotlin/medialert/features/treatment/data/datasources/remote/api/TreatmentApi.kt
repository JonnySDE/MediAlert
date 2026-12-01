package com.cursokotlin.medialert.features.treatment.data.datasources.remote.api

import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.DoseEventsRequestDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.DoseEventsResponseDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.StartTreatmentRequestDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.SyncResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TreatmentApi {
    /**
     * Sin `desde` devuelve todas las recetas y tomas del paciente.
     * Con `desde` (la horaServidor anterior) solo lo que cambió desde entonces.
     */
    @GET("patient/sync")
    suspend fun sync(@Query("desde") since: String?): SyncResponseDto

    /** Genera todas las tomas a partir de la primera. Las tomas nuevas se traen después con sync. */
    @POST("patient/prescriptions/{id}/start")
    suspend fun startTreatment(@Path("id") prescriptionId: String, @Body body: StartTreatmentRequestDto)

    /** Envía en lote las respuestas guardadas en el celular. */
    @POST("patient/dose-events")
    suspend fun sendDoseEvents(@Body body: DoseEventsRequestDto): DoseEventsResponseDto
}
