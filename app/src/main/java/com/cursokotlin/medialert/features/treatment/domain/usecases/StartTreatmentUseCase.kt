package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import javax.inject.Inject

/** El paciente elige la hora de la primera toma y la API genera todas las tomas. Requiere internet. */
class StartTreatmentUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    suspend operator fun invoke(prescriptionId: String, firstDoseAtMillis: Long): AppResult<Unit> =
        repository.startTreatment(prescriptionId, firstDoseAtMillis)
}
