package com.cursokotlin.medialert.core.network

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

@Serializable
private data class ErrorDetail(
    val campo: String? = null,
    val mensaje: String? = null,
)

@Serializable
private data class ErrorBody(
    val codigo: String? = null,
    val mensaje: String? = null,
    val detalles: List<ErrorDetail>? = null,
)

private val errorJson = Json { ignoreUnknownKeys = true }

private const val CREDENCIALES_INVALIDAS = "CREDENCIALES_INVALIDAS"
private const val ROL_INCORRECTO = "ROL_INCORRECTO"
private const val EMAIL_EN_USO = "EMAIL_EN_USO"
private const val VALIDACION = "VALIDACION"

suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        AppResult.Failure(AppError.Network)
    } catch (e: HttpException) {
        AppResult.Failure(e.toAppError())
    } catch (e: Exception) {
        AppResult.Failure(AppError.Unknown)
    }

private fun HttpException.toAppError(): AppError {
    val body = errorBody()
    return when (code()) {
        // En el login, 401 es contraseña incorrecta; en cualquier otra ruta, la sesión expiró
        401 -> if (body?.codigo == CREDENCIALES_INVALIDAS) AppError.InvalidCredentials else AppError.SessionExpired
        403 -> if (body?.codigo == ROL_INCORRECTO) AppError.RoleMismatch else AppError.Forbidden
        409 -> if (body?.codigo == EMAIL_EN_USO) AppError.EmailInUse else AppError.Server(body?.mensaje)
        422 -> if (body?.codigo == VALIDACION) AppError.Validation(body.detalles.toFieldMap()) else AppError.Server(body?.mensaje)
        else -> AppError.Server(body?.mensaje)
    }
}

private fun List<ErrorDetail>?.toFieldMap(): Map<String, String> =
    orEmpty().mapNotNull { detail ->
        val field = detail.campo
        val message = detail.mensaje
        if (field != null && message != null) field to message else null
    }.toMap()

private fun HttpException.errorBody(): ErrorBody? = runCatching {
    val body = response()?.errorBody()?.string().orEmpty()
    errorJson.decodeFromString<ErrorBody>(body)
}.getOrNull()