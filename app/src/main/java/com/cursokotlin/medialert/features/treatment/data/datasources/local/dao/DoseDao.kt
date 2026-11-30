package com.cursokotlin.medialert.features.treatment.data.datasources.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.DoseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseDao {

    /** Tomas en un rango de horas, sin las canceladas por el médico. */
    @Query(
        "SELECT * FROM doses WHERE scheduledAtMillis >= :fromMillis AND scheduledAtMillis < :toMillis " +
            "AND status != 'CANCELLED' ORDER BY scheduledAtMillis",
    )
    fun observeBetween(fromMillis: Long, toMillis: Long): Flow<List<DoseEntity>>

    @Query("SELECT * FROM doses WHERE id = :id")
    suspend fun getById(id: String): DoseEntity?

    @Query("SELECT COUNT(*) FROM doses WHERE status = :status")
    suspend fun countByStatus(status: String): Int

    /** Inserta o reemplaza por id, como pide la API al sincronizar. */
    @Upsert
    suspend fun upsertAll(doses: List<DoseEntity>)
}
