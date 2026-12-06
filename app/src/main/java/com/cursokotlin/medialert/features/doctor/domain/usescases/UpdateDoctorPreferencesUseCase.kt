package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class UpdateDoctorPreferencesUseCase @Inject constructor(
    private val repository: DoctorRepository,
) {
    suspend operator fun invoke(
        notifyAlerts: Boolean? = null,
        notifyNewPatients: Boolean? = null,
    ): AppResult<DoctorProfile> =
        repository.updatePreferences(
            notifyAlerts = notifyAlerts,
            notifyNewPatients = notifyNewPatients,
        )
}