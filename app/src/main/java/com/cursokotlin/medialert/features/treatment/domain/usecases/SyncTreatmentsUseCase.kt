package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import javax.inject.Inject

/** Trae de la API las recetas y tomas nuevas o cambiadas y las guarda en la base local. */
class SyncTreatmentsUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    suspend operator fun invoke(): AppResult<Unit> =
        repository.sync()
}
