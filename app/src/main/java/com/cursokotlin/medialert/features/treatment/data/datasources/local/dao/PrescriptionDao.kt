package com.cursokotlin.medialert.features.treatment.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PrescriptionEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PrescriptionWithCounts
import kotlinx.coroutines.flow.Flow

// Cada receta con cuántas tomas lleva tomadas, omitidas y perdidas
private const val WITH_COUNTS = """
    SELECT p.*,
        (SELECT COUNT(*) FROM doses d WHERE d.prescriptionId = p.id AND d.status = 'TAKEN') AS takenDoses,
        (SELECT COUNT(*) FROM doses d WHERE d.prescriptionId = p.id AND d.status = 'SKIPPED') AS skippedDoses,
        (SELECT COUNT(*) FROM doses d WHERE d.prescriptionId = p.id AND d.status = 'MISSED') AS missedDoses
    FROM prescriptions p
"""

@Dao
interface PrescriptionDao {

    @Query("$WITH_COUNTS WHERE p.status IN (:statuses) ORDER BY p.createdAtMillis DESC")
    fun observeByStatus(statuses: List<String>): Flow<List<PrescriptionWithCounts>>

    @Query("$WITH_COUNTS WHERE p.id = :id")
    fun observeById(id: String): Flow<PrescriptionWithCounts?>

    /** Inserta o reemplaza por id: la API puede volver a mandar la misma receta al sincronizar. */
    @Upsert
    suspend fun upsertAll(prescriptions: List<PrescriptionEntity>)
}
