package com.cursokotlin.medialert.features.treatment.domain.usecases

import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Tomas de un rango en cualquier estado, para programar o quitar sus alarmas. */
class ObserveDosesForRemindersUseCase @Inject constructor(
    private val repository: TreatmentRepository,
) {
    operator fun invoke(fromMillis: Long, toMillis: Long): Flow<List<Dose>> =
        repository.observeDosesForReminders(fromMillis, toMillis)
}
