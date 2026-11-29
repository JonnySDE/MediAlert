package com.cursokotlin.medialert.core.network

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

@Serializable
private data class ErrorBody(val message: String? = null)

private val errorJson = Json { ignoreUnknownKeys = true }


suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        AppResult.Failure(AppError.Network)
    } catch (e: HttpException) {
        AppResult.Failure(
            when (e.code()) {
                401 -> AppError.InvalidCredentials
                403 -> AppError.Forbidden
                else -> AppError.Server(e.serverMessage())
            },
        )
    } catch (e: Exception) {
        AppResult.Failure(AppError.Unknown)
    }

private fun HttpException.serverMessage(): String? = runCatching {
    val body = response()?.errorBody()?.string().orEmpty()
    errorJson.decodeFromString<ErrorBody>(body).message
}.getOrNull()