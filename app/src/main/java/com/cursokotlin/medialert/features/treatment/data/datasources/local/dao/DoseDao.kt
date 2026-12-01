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

    @Query("SELECT * FROM doses WHERE id = :id")
    fun observeById(id: String): Flow<DoseEntity?>

    /** Todas las tomas del rango, incluidas las canceladas, para poner o quitar sus alarmas. */
    @Query("SELECT * FROM doses WHERE scheduledAtMillis >= :fromMillis AND scheduledAtMillis < :toMillis")
    fun observeAllBetween(fromMillis: Long, toMillis: Long): Flow<List<DoseEntity>>

    @Query("SELECT COUNT(*) FROM doses WHERE status = :status")
    suspend fun countByStatus(status: String): Int

    /** Tomas que el paciente respondió sin internet y todavía no llegan a la API. */
    @Query("SELECT id FROM doses WHERE pendingSync = 1")
    suspend fun pendingSyncIds(): List<String>

    @Query("UPDATE doses SET pendingSync = 0 WHERE id IN (:ids)")
    suspend fun clearPendingSync(ids: List<String>)

    /** Inserta o reemplaza por id, como pide la API al sincronizar. */
    @Upsert
    suspend fun upsertAll(doses: List<DoseEntity>)
}
