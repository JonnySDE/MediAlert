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

@Serializable
data class ConteoTomasDto(
    val total: Int = 0,
    val tomadas: Int = 0,
    val omitidas: Int = 0,
    val perdidas: Int = 0,
    val pendientes: Int = 0,
    val canceladas: Int = 0,
)

@Serializable
data class RecetaSalidaDto(
    val id: String,
    val medicamento: String,
    val dosis: String,
    val intervaloHoras: Int,
    val duracionDias: Int,
    val indicaciones: String? = null,
    val estado: String,
    val conteo: ConteoTomasDto = ConteoTomasDto(),
    val cumplimiento: Int? = null,
)

/** Cumplimiento del paciente con todas las recetas de este médico, como lo manda la API. */
@Serializable
data class CumplimientoDto(
    val porcentaje: Int? = null,
    val tomadas: Int = 0,
    val omitidas: Int = 0,
    val perdidas: Int = 0,
    val resueltas: Int = 0,
)

@Serializable
data class PacienteDetalleDto(
    val id: String,
    val nombre: String,
    val email: String,
    val vinculadoEn: String = "",
    val cumplimiento: CumplimientoDto = CumplimientoDto(),
    val recetas: List<RecetaSalidaDto> = emptyList(),
)

@Serializable
data class PersonaResumenDto(
    val id: String = "",
    val nombre: String = "",
)

@Serializable
data class TomaSalidaDto(
    val id: String,
    val programadaEn: String,
    val estado: String,
    val tomadaEn: String? = null,
    val respondidaEn: String? = null,
    val posposiciones: Int = 0,
    val pospuestaHasta: String? = null,
)

@Serializable
data class RecetaDetalleDto(
    val id: String,
    val medicamento: String,
    val dosis: String,
    val intervaloHoras: Int,
    val duracionDias: Int,
    val indicaciones: String? = null,
    val estado: String,
    val paciente: PersonaResumenDto = PersonaResumenDto(),
    val conteo: ConteoTomasDto = ConteoTomasDto(),
    val cumplimiento: Int? = null,
    val finalizaEn: String? = null,
    val tomas: List<TomaSalidaDto> = emptyList(),
)

@Serializable
data class RecetaEntradaDto(
    val medicamento: String,
    val dosis: String,
    val intervaloHoras: Int,
    val duracionDias: Int,
    val indicaciones: String? = null,
    val metodoFirma: String,
)

@Serializable
data class VerifyPasswordRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class RecetaResumenAlertaDto(
    val id: String = "",
    val medicamento: String = "",
    val dosis: String = "",
)

@Serializable
data class AlertaSalidaDto(
    val id: String,
    val pacienteId: String? = null,
    val paciente: PersonaResumenDto? = null,
    val recetaId: String? = null,
    val receta: RecetaResumenAlertaDto? = null,
    val medicamento: String? = null,
    val dosis: String? = null,
    val perdidas: Int = 0,
    val creadaEn: String = "",
    val leidaEn: String? = null,
)

@Serializable
data class PreferenciasDto(
    val avisarAlertas: Boolean = true,
    val avisarVinculos: Boolean = true,
    val avisarConsultas: Boolean = true,
    val vibracion: Boolean = true,
    val linterna: Boolean = true,
)

@Serializable
data class DoctorProfileDto(
    val id: String = "",
    val nombre: String = "",
    val email: String = "",
    val preferencias: PreferenciasDto = PreferenciasDto(),
)

@Serializable
data class PreferenciasEntradaDto(
    val avisarAlertas: Boolean? = null,
    val avisarVinculos: Boolean? = null,
)
