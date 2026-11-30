package com.cursokotlin.medialert.features.doctor.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class PatientSummaryDto(
    val id: String,
    val nombre: String,
    val email: String,
    val vinculadoEn: String,
    val recetasActivas: Int,
    val medicamentoPrincipal: String? = null,
    val cumplimiento: Int? = null,
    val perdidasSeguidas: Int = 0,
    val tomasPospuestas: Int = 0,
    val alertasSinLeer: Int = 0,
    val consultasSinLeer: Int = 0,
)

@Serializable
data class LinkCodeDto(
    val codigo: String,
    val expiraEn: String,
    val vigenciaSegundos: Int,
)