package com.cursokotlin.medialert.core.network

import com.cursokotlin.medialert.BuildConfig
import com.cursokotlin.medialert.core.session.SessionStorage
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
private data class RefreshRequest(val refreshToken: String)

@Serializable
private data class RefreshResponse(val accessToken: String, val refreshToken: String)

/**
 * El accessToken dura 60 minutos. Cuando la API responde 401, se pide uno nuevo con el
 * refreshToken (dura 30 días) y se repite la petición, sin que el usuario lo note.
 * Si el refreshToken ya no sirve, se borra la sesión y la app regresa al inicio de sesión.
 */
@Singleton
class TokenAuthenticator @Inject constructor(
    private val sessionStorage: SessionStorage,
) : Authenticator {

    private val json = Json { ignoreUnknownKeys = true }

    // Cliente aparte, sin este Authenticator, para no entrar en un ciclo
    private val client = OkHttpClient()

    override fun authenticate(route: Route?, response: Response): Request? {
        // Un 401 en login, registro o la propia renovación es una respuesta normal, no una sesión vencida
        if (response.request.url.encodedPath.contains("/auth/")) return null
        // Si la petición ya se repitió una vez, no se intenta de nuevo
        if (response.priorResponse != null) return null

        synchronized(this) {
            val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            val current = runBlocking { sessionStorage.getToken() } ?: return null
            // Otra petición ya renovó el token mientras esta esperaba
            if (current != sentToken) return response.request.withToken(current)

            val refreshToken = runBlocking { sessionStorage.getRefreshToken() } ?: return null
            val renewed = refresh(refreshToken) ?: return null
            runBlocking {
                val role = sessionStorage.getRole() ?: return@runBlocking
                sessionStorage.save(renewed.accessToken, renewed.refreshToken, role)
            }
            return response.request.withToken(renewed.accessToken)
        }
    }

    private fun refresh(refreshToken: String): RefreshResponse? {
        val body = json.encodeToString(RefreshRequest.serializer(), RefreshRequest(refreshToken))
            .toRequestBody("application/json".toMediaType())
        val request = Request.Builder().url(BuildConfig.API_BASE_URL + "auth/refresh").post(body).build()
        return try {
            client.newCall(request).execute().use { result ->
                when {
                    result.isSuccessful -> json.decodeFromString(RefreshResponse.serializer(), result.body!!.string())
                    // El refreshToken venció o fue revocado: la sesión ya no sirve
                    result.code in 400..499 -> {
                        runBlocking { sessionStorage.clear() }
                        null
                    }
                    else -> null
                }
            }
        } catch (e: IOException) {
            // Sin internet: se conserva la sesión para intentarlo después
            null
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}
