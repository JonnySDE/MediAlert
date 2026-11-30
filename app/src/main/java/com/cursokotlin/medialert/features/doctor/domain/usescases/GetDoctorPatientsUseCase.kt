package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class GetDoctorPatientsUseCase @Inject constructor(
    private val repository: DoctorRepository,
) {
    suspend operator fun invoke(): AppResult<List<LinkedPatient>> {
        return when (val result = repository.getPatients()) {
            is AppResult.Success -> AppResult.Success(
                result.data.sortedByDescending { it.priorityScore }
            )
            is AppResult.Failure -> result
        }
    }
}