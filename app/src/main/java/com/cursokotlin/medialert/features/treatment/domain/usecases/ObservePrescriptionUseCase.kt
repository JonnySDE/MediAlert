package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import kotlinx.coroutines.flow.Flow
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import javax.inject.Inject

/** Una receta, por ejemplo para la pantalla Iniciar tratamiento. */
class ObservePrescriptionUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    operator fun invoke(id: String): Flow<Prescription?> =
        repository.observePrescription(id)
}
