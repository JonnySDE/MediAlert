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
data class StartTreatmentRequestDto(
    /** Hora de la primera toma en ISO 8601 UTC. */
    val primeraToma: String,
)

@Serializable
data class DoseEventDto(
    /** Lo genera el celular; reenviar el mismo id no duplica la respuesta. */
    val id: String,
    val tomaId: String,
    /** TOMAR, POSPONER u OMITIR */
    val tipo: String,
    val ocurridoEn: String,
)

@Serializable
data class DoseEventsRequestDto(
    val eventos: List<DoseEventDto>,
)

@Serializable
data class DoseEventResultDto(
    val id: String,
    /** APLICADO, DUPLICADO o RECHAZADO */
    val resultado: String,
    val motivo: String? = null,
    /** Cómo quedó la toma en la API; puede venir vacío si el evento ya se había recibido. */
    val toma: DoseDto? = null,
)

@Serializable
data class DoseEventsResponseDto(
    val resultados: List<DoseEventResultDto>,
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
