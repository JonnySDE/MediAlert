package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class GetDoctorAlertsUseCase @Inject constructor(
    private val repository: DoctorRepository,
) {
    suspend operator fun invoke(): AppResult<List<DoctorAlert>> =
        repository.getAlerts()
}