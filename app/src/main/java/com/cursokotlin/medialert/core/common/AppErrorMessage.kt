package com.cursokotlin.medialert.core.common

fun AppError.toMessage(): String = when (this) {
    AppError.Network -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    AppError.InvalidCredentials -> "Correo o contraseña incorrectos."
    AppError.SessionExpired -> "Tu sesión expiró, inicia sesión de nuevo."
    AppError.Forbidden -> "No tienes permiso para realizar esta acción."
    AppError.RoleMismatch -> "Esta cuenta no corresponde al perfil seleccionado."
    is AppError.Server -> message ?: "El servidor no pudo procesar la solicitud."
    AppError.EmailInUse -> "Ese correo ya está registrado."
    is AppError.Validation -> "Revisa los campos marcados."
    AppError.Unknown -> "Ocurrió un error inesperado."
}
