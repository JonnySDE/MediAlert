package com.cursokotlin.medialert.features.doctor.data.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.api.DoctorApi
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.mapper.toDomain
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class DoctorRepositoryImpl @Inject constructor(
    private val api: DoctorApi,
) : DoctorRepository {

    override suspend fun getPatients(): AppResult<List<LinkedPatient>> =
        safeApiCall { api.getPatients().map { it.toDomain() } }

    override suspend fun generateLinkCode(): AppResult<LinkCode> =
        safeApiCall { api.generateLinkCode().toDomain() }
}