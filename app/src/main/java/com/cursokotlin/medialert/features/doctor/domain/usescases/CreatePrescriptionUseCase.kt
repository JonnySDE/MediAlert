package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class CreatePrescriptionUseCase @Inject constructor(
    private val repository: DoctorRepository,
) {
    suspend operator fun invoke(
        patientId: String,
        prescription: NewPrescription,
    ): AppResult<PrescriptionSummary> = repository.createPrescription(patientId, prescription)
}