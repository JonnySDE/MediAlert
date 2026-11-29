package com.cursokotlin.medialert.features.notifications.data.datasources.firebase

import com.cursokotlin.medialert.features.notifications.domain.entities.PushMessage

/**
 * La API manda mensajes de datos con las llaves tipo, entidadId, titulo y cuerpo.
 * Si falta alguna, el mensaje no es de MediAlert y se ignora.
 */
fun Map<String, String>.toPushMessage(): PushMessage? {
    val type = this["tipo"] ?: return null
    val entityId = this["entidadId"] ?: return null
    return PushMessage(
        type = type,
        entityId = entityId,
        title = this["titulo"] ?: "MediAlert",
        body = this["cuerpo"].orEmpty(),
    )
}
