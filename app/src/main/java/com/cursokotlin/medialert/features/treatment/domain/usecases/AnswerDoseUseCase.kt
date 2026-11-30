package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import javax.inject.Inject

/** Responde una toma con Tomar, Posponer u Omitir. Se guarda aunque no haya internet. */
class AnswerDoseUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    suspend operator fun invoke(doseId: String, action: DoseAction): AppResult<Unit> =
        repository.answerDose(doseId, action)
}
