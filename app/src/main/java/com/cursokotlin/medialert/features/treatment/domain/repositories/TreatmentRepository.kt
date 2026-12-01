package com.cursokotlin.medialert.features.treatment.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionFilter
import kotlinx.coroutines.flow.Flow

/**
 * Tratamientos del paciente. Los observe* leen de la base local (Room), así que funcionan
 * sin internet; sync() los actualiza desde la API.
 */
interface TreatmentRepository {
    fun observeDoses(fromMillis: Long, toMillis: Long): Flow<List<Dose>>
    fun observeDose(id: String): Flow<Dose?>

    /** Tomas del rango en cualquier estado; las usan las alarmas para saber cuáles quitar. */
    fun observeDosesForReminders(fromMillis: Long, toMillis: Long): Flow<List<Dose>>
    fun observePrescriptions(filter: PrescriptionFilter): Flow<List<Prescription>>
    fun observePrescription(id: String): Flow<Prescription?>
    suspend fun sync(): AppResult<Unit>
    suspend fun startTreatment(prescriptionId: String, firstDoseAtMillis: Long): AppResult<Unit>
    suspend fun answerDose(doseId: String, action: DoseAction): AppResult<Unit>
    suspend fun getAdherence(): AppResult<Adherence>
}
