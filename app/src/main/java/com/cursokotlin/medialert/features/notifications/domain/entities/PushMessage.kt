package com.cursokotlin.medialert.features.notifications.domain.entities

/**
 * Aviso que manda la API por Firebase. Nunca trae datos de salud: solo el tipo y el id
 * de lo que cambió, más el texto genérico que se muestra en la notificación.
 */
data class PushMessage(
    val type: String,
    val entityId: String,
    val title: String,
    val body: String,
)
