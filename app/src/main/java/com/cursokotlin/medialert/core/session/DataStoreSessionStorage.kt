package com.cursokotlin.medialert.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(name = "session")

@Singleton
class DataStoreSessionStorage @Inject constructor(
    @ApplicationContext private val context: Context,
) : SessionStorage {

    private val tokenKey = stringPreferencesKey("token")
    private val roleKey = stringPreferencesKey("role")

    override suspend fun save(token: String, role: Role) {
        context.sessionDataStore.edit {
            it[tokenKey] = token
            it[roleKey] = role.name
        }
    }

    override suspend fun getToken(): String? =
        context.sessionDataStore.data.first()[tokenKey]

    override suspend fun getRole(): Role? =
        context.sessionDataStore.data.first()[roleKey]
            ?.let { runCatching { Role.valueOf(it) }.getOrNull() }

    override suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}