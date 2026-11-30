package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import javax.inject.Inject

/** Cumplimiento general del paciente para la pantalla Historial. */
class GetAdherenceUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    suspend operator fun invoke(): AppResult<Adherence> =
        repository.getAdherence()
}
