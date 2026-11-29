package com.cursokotlin.medialert.core.common

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

sealed interface AppError {
    data object Network : AppError
    data object InvalidCredentials : AppError
    data object SessionExpired : AppError
    data object Forbidden : AppError
    data object RoleMismatch : AppError
    data class Server(val message: String?) : AppError
    data object Unknown : AppError

    data object EmailInUse : AppError
    data class Validation(val fields: Map<String, String>) : AppError
}
