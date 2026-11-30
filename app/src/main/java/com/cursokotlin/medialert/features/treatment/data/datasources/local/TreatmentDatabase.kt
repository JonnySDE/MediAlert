package com.cursokotlin.medialert.features.treatment.data.datasources.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.DoseDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.dao.PrescriptionDao
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.DoseEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PrescriptionEntity

/** Base local de MediAlert: guarda recetas y tomas para verlas sin conexión. */
@Database(
    entities = [PrescriptionEntity::class, DoseEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class TreatmentDatabase : RoomDatabase() {
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun doseDao(): DoseDao

    companion object {
        const val NAME = "medialert.db"
    }
}
