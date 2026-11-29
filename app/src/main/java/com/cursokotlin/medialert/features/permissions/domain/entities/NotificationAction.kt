package com.cursokotlin.medialert.features.permissions.domain.entities

enum class NotificationAction {
    /** Mostrar el diálogo del sistema. */
    REQUEST_PERMISSION,

    /** Ya no se puede preguntar: llevar al usuario a los ajustes de la app. */
    OPEN_SETTINGS,
}