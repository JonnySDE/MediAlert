package com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class LinkedDoctorDto(
    val id: String,
    val nombre: String,
    val email: String,
    val telefono: String? = null,
    val vinculadoEn: String,
    val tratamientosActivos: List<DoctorTreatmentDto> = emptyList(),
)

@Serializable
data class DoctorTreatmentDto(
    val id: String,
    val medicamento: String,
    val dosis: String,
    /** POR_INICIAR o EN_CURSO */
    val estado: String,
)

@Serializable
data class RedeemCodeRequestDto(val codigo: String)

@Serializable
data class ConsultationRequestDto(
    val motivo: String,
    val mensaje: String,
    val recetaId: String? = null,
)
