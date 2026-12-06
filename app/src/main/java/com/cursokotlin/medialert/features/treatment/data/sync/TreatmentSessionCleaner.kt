package com.cursokotlin.medialert.features.treatment.data.sync

import com.cursokotlin.medialert.core.session.SessionCleaner
import com.cursokotlin.medialert.features.treatment.data.datasources.local.SyncStateLocalDataSource
import com.cursokotlin.medialert.features.treatment.data.datasources.local.TreatmentDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Al cerrar sesión borra las recetas y tomas guardadas, para que otra cuenta no las vea. */
class TreatmentSessionCleaner @Inject constructor(
    private val database: TreatmentDatabase,
    private val syncState: SyncStateLocalDataSource,
    private val doseEventsScheduler: DoseEventsScheduler,
) : SessionCleaner {

    override val order = 2

    override suspend fun clear() {
        doseEventsScheduler.cancel()
        withContext(Dispatchers.IO) { database.clearAllTables() }
        // Sin fecha guardada, la siguiente cuenta descarga todo desde cero
        syncState.clear()
    }
}
