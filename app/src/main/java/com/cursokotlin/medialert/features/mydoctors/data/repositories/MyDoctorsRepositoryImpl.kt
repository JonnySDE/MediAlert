package com.cursokotlin.medialert.features.mydoctors.data.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.api.MyDoctorsApi
import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.mapper.toDomain
import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models.ConsultationRequestDto
import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models.RedeemCodeRequestDto
import com.cursokotlin.medialert.features.mydoctors.domain.entities.LinkedDoctor
import com.cursokotlin.medialert.features.mydoctors.domain.repositories.MyDoctorsRepository
import javax.inject.Inject

class MyDoctorsRepositoryImpl @Inject constructor(
    private val api: MyDoctorsApi,
) : MyDoctorsRepository {

    override suspend fun getDoctors(): AppResult<List<LinkedDoctor>> =
        safeApiCall { api.getDoctors().map { it.toDomain() } }

    override suspend fun link(code: String): AppResult<LinkedDoctor> =
        safeApiCall { api.redeem(RedeemCodeRequestDto(code)).toDomain() }

    override suspend fun sendConsultation(
        doctorId: String,
        subject: String,
        message: String,
        prescriptionId: String?,
    ): AppResult<Unit> =
        safeApiCall { api.sendConsultation(doctorId, ConsultationRequestDto(subject, message, prescriptionId)) }
}
