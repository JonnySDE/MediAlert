package com.cursokotlin.medialert.features.doctor.data.datasources.remote.api

import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PatientSummaryDto
import retrofit2.http.GET

interface DoctorApi {
    @GET("doctor/patients")
    suspend fun getPatients(): List<PatientSummaryDto>
}