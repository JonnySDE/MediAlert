package com.cursokotlin.medialert.features.treatment.data.datasources.remote.models

import kotlinx.serialization.Serializable

// Mismos nombres que la API (JSON en camelCase y en español). Las fechas llegan en ISO 8601 UTC.

@Serializable
data class SyncResponseDto(
    /** Hora del servidor en esta respuesta: se envía como `desde` en la siguiente sincronización. */
    val horaServidor: String,
    val recetas: List<PrescriptionDto>,
    val tomas: List<DoseDto>,
)

@Serializable
data class PersonDto(
    val id: String,
    val nombre: String,
)

@Serializable
data class DoseCountDto(
    val total: Int,
)

@Serializable
data class PrescriptionDto(
    val id: String,
    val medicamento: String,
    val dosis: String,
    val intervaloHoras: Int,
    val duracionDias: Int,
    val indicaciones: String? = null,
    /** POR_INICIAR, EN_CURSO, FINALIZADA o CANCELADA */
    val estado: String,
    val medico: PersonDto,
    val conteo: DoseCountDto,
    val creadaEn: String,
    val iniciadaEn: String? = null,
    val finalizaEn: String? = null,
    val finalizadaEn: String? = null,
    val canceladaEn: String? = null,
    val actualizadaEn: String,
)

@Serializable
data class DoseDto(
    val id: String,
    val recetaId: String,
    val medicamento: String,
    val dosis: String,
    val indicaciones: String? = null,
    val programadaEn: String,
    /** PENDIENTE, TOMADA, OMITIDA, PERDIDA o CANCELADA */
    val estado: String,
    val tomadaEn: String? = null,
    val posposiciones: Int,
    val maxPosposiciones: Int,
    val pospuestaHasta: String? = null,
    val limiteRespuesta: String,
    val actualizadaEn: String,
)
