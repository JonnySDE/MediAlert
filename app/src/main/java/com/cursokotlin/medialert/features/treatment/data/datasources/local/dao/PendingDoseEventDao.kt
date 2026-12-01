package com.cursokotlin.medialert.features.treatment.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PendingDoseEventEntity

@Dao
interface PendingDoseEventDao {

    @Insert
    suspend fun insert(event: PendingDoseEventEntity)

    /** En el orden en que el paciente respondió. */
    @Query("SELECT * FROM pending_dose_events ORDER BY occurredAtMillis")
    suspend fun getAll(): List<PendingDoseEventEntity>

    @Query("DELETE FROM pending_dose_events WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
