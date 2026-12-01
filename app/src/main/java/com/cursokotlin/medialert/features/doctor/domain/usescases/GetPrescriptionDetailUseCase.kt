package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject

class GetPrescriptionDetailUseCase @Inject constructor(
    private val repository: DoctorRepository,
) {
    suspend operator fun invoke(prescriptionId: String): AppResult<PrescriptionDetail> =
        repository.getPrescriptionDetail(prescriptionId)
}