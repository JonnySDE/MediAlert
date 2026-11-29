package com.cursokotlin.medialert.features.permissions.data.datasource.remote.models

import kotlinx.serialization.Serializable

/** Solo se cambian los campos enviados; los nulos no viajan en el JSON. */
@Serializable
data class PreferencesRequestDto(
    val linterna: Boolean? = null,
    val vibracion: Boolean? = null,
)