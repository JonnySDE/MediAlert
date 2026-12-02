package com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.api

import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models.ConsultationRequestDto
import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models.LinkedDoctorDto
import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models.RedeemCodeRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface MyDoctorsApi {
    @GET("patient/doctors")
    suspend fun getDoctors(): List<LinkedDoctorDto>

    @POST("patient/link-codes/redeem")
    suspend fun redeem(@Body body: RedeemCodeRequestDto): LinkedDoctorDto

    @POST("patient/doctors/{id}/consultations")
    suspend fun sendConsultation(@Path("id") doctorId: String, @Body body: ConsultationRequestDto)
}
