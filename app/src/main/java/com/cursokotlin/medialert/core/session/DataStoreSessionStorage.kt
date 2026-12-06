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
    // Sirve para pedir un token nuevo con POST /auth/refresh cuando el actual expire (60 min)
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val roleKey = stringPreferencesKey("role")
    private val nameKey = stringPreferencesKey("name")
    private val emailKey = stringPreferencesKey("email")

    override suspend fun save(accessToken: String, refreshToken: String, role: Role) {
        context.sessionDataStore.edit {
            it[tokenKey] = accessToken
            it[refreshTokenKey] = refreshToken
            it[roleKey] = role.name
        }
    }

    override suspend fun getToken(): String? =
        context.sessionDataStore.data.first()[tokenKey]

    override suspend fun getRefreshToken(): String? =
        context.sessionDataStore.data.first()[refreshTokenKey]

    override suspend fun getRole(): Role? =
        context.sessionDataStore.data.first()[roleKey]
            ?.let { runCatching { Role.valueOf(it) }.getOrNull() }

    override suspend fun saveUser(name: String, email: String) {
        context.sessionDataStore.edit {
            it[nameKey] = name
            it[emailKey] = email
        }
    }

    override suspend fun getUserName(): String? = context.sessionDataStore.data.first()[nameKey]

    override suspend fun getUserEmail(): String? = context.sessionDataStore.data.first()[emailKey]

    override suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
