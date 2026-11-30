package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionFilter
import kotlinx.coroutines.flow.Flow
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import javax.inject.Inject

/** Recetas activas (Mis recetas) o pasadas (Historial), siempre desde la base local. */
class ObservePrescriptionsUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    operator fun invoke(filter: PrescriptionFilter): Flow<List<Prescription>> =
        repository.observePrescriptions(filter)
}
