package com.cursokotlin.medialert.features.doctor.data.datasources.remote.api

import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.AlertaSalidaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.DoctorProfileDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.LinkCodeDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.LogoutEntradaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PacienteDetalleDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PatientSummaryDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PreferenciasEntradaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.RecetaDetalleDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.RecetaEntradaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.RecetaSalidaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.VerifyPasswordRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface DoctorApi {
    @GET("doctor/patients")
    suspend fun getPatients(): List<PatientSummaryDto>

    @POST("doctor/link-codes")
    suspend fun generateLinkCode(): LinkCodeDto

    @GET("doctor/patients/{patientId}")
    suspend fun getPatientDetail(@Path("patientId") patientId: String): PacienteDetalleDto

    @POST("doctor/prescriptions/{prescriptionId}/cancel")
    suspend fun cancelPrescription(@Path("prescriptionId") prescriptionId: String): RecetaSalidaDto

    @GET("doctor/prescriptions/{prescriptionId}")
    suspend fun getPrescriptionDetail(@Path("prescriptionId") prescriptionId: String): RecetaDetalleDto

    @POST("doctor/patients/{patientId}/prescriptions")
    suspend fun createPrescription(
        @Path("patientId") patientId: String,
        @Body body: RecetaEntradaDto,
    ): RecetaSalidaDto

    @POST("auth/login")
    suspend fun verifyPassword(
        @Body body: VerifyPasswordRequestDto,
    ): okhttp3.ResponseBody

    @GET("doctor/alerts")
    suspend fun getAlerts(): List<AlertaSalidaDto>

    @POST("doctor/alerts/{alertId}/read")
    suspend fun markAlertAsRead(@Path("alertId") alertId: String): AlertaSalidaDto

    @GET("users/me")
    suspend fun getProfile(): DoctorProfileDto

    @PATCH("users/me/preferences")
    suspend fun updatePreferences(@Body body: PreferenciasEntradaDto): DoctorProfileDto

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutEntradaDto = LogoutEntradaDto()): Response<Unit>
}