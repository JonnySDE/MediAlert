package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class GetPatientDetailUseCase @Inject constructor(
    private val repository: DoctorRepository,
) {
    suspend operator fun invoke(patientId: String): AppResult<PatientDetail> =
        repository.getPatientDetail(patientId)
}