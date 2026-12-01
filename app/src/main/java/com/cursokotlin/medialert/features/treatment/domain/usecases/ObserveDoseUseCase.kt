package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Una toma, por ejemplo la que está sonando en la pantalla de recordatorio. */
class ObserveDoseUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    operator fun invoke(id: String): Flow<Dose?> = repository.observeDose(id)
}
