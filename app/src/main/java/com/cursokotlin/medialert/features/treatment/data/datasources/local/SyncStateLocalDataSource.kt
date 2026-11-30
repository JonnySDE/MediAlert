package com.cursokotlin.medialert.features.treatment.data.datasources.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.syncDataStore by preferencesDataStore(name = "treatment_sync")

/** Recuerda hasta cuándo se sincronizó, para pedirle a la API solo lo que cambió después. */
@Singleton
class SyncStateLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val lastServerTimeKey = stringPreferencesKey("last_server_time")

    /** null = nunca se ha sincronizado: la API devuelve todo. */
    suspend fun lastServerTime(): String? = context.syncDataStore.data.first()[lastServerTimeKey]

    suspend fun saveLastServerTime(serverTime: String) {
        context.syncDataStore.edit { it[lastServerTimeKey] = serverTime }
    }

    suspend fun clear() {
        context.syncDataStore.edit { it.clear() }
    }
}
