package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import kotlinx.coroutines.flow.Flow
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import javax.inject.Inject

/** Tomas entre dos horas: para Hoy, del inicio al fin del día local del paciente. */
class ObserveDosesUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    operator fun invoke(fromMillis: Long, toMillis: Long): Flow<List<Dose>> =
        repository.observeDoses(fromMillis, toMillis)
}
