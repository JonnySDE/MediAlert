package com.cursokotlin.medialert.features.doctor.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient

interface DoctorRepository {
    suspend fun getPatients(): AppResult<List<LinkedPatient>>
    suspend fun generateLinkCode(): AppResult<LinkCode>
}