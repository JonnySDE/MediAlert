package com.cursokotlin.medialert.features.mydoctors.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.mydoctors.domain.entities.LinkedDoctor

interface MyDoctorsRepository {
    suspend fun getDoctors(): AppResult<List<LinkedDoctor>>
    suspend fun link(code: String): AppResult<LinkedDoctor>
    suspend fun sendConsultation(
        doctorId: String,
        subject: String,
        message: String,
        prescriptionId: String?,
    ): AppResult<Unit>
}
