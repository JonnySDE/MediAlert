package com.cursokotlin.medialert.features.doctor.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.AlertaSalidaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.ConteoTomasDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.DoctorProfileDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.LinkCodeDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PacienteDetalleDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PatientSummaryDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.RecetaSalidaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.RecetaDetalleDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.RecetaEntradaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.TomaSalidaDto
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseCount
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseItem
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary

fun PatientSummaryDto.toDomain(): LinkedPatient = LinkedPatient(
    id = id,
    name = nombre,
    email = email,
    linkedAt = vinculadoEn,
    activePrescriptions = recetasActivas,
    mainMedication = medicamentoPrincipal,
    adherencePercent = cumplimiento,
    consecutiveMissedDoses = perdidasSeguidas,
    postponedDoses = tomasPospuestas,
    unreadAlerts = alertasSinLeer,
    unreadConsultations = consultasSinLeer,
)

fun LinkCodeDto.toDomain(): LinkCode = LinkCode(
    code = codigo,
    expiresAt = expiraEn,
    validSeconds = vigenciaSegundos,
)

fun ConteoTomasDto.toDomain(): DoseCount = DoseCount(
    total = total,
    taken = tomadas,
    skipped = omitidas,
    missed = perdidas,
    pending = pendientes,
    cancelled = canceladas,
)

fun String.toPrescriptionStatus(): PrescriptionStatus = when (uppercase()) {
    "POR_INICIAR" -> PrescriptionStatus.PENDING_START
    "ACTIVA", "EN_CURSO" -> PrescriptionStatus.ACTIVE
    "FINALIZADA", "COMPLETADA" -> PrescriptionStatus.FINISHED
    else -> PrescriptionStatus.CANCELLED
}

fun RecetaSalidaDto.toDomain(): PrescriptionSummary = PrescriptionSummary(
    id = id,
    medication = medicamento,
    dose = dosis,
    intervalHours = intervaloHoras,
    durationDays = duracionDias,
    instructions = indicaciones,
    status = estado.toPrescriptionStatus(),
    doseCount = conteo.toDomain(),
    adherencePercent = cumplimiento,
)

fun PacienteDetalleDto.toDomain(): PatientDetail = PatientDetail(
    id = id,
    name = nombre,
    email = email,
    linkedAt = vinculadoEn,
    adherencePercent = cumplimiento.porcentaje,
    // La API da el cumplimiento de todas sus recetas; pendientes y canceladas no cuentan aquí
    doseCount = DoseCount(
        total = cumplimiento.resueltas,
        taken = cumplimiento.tomadas,
        skipped = cumplimiento.omitidas,
        missed = cumplimiento.perdidas,
        pending = 0,
        cancelled = 0,
    ),
    prescriptions = recetas.map { it.toDomain() },
)

fun String.toDoseStatus(): DoseStatus = when (uppercase()) {
    "PENDIENTE" -> DoseStatus.PENDING
    "EN_CURSO", "AHORA", "POSPUESTA", "NOTIFICADA" -> DoseStatus.DUE_NOW
    "TOMADA" -> DoseStatus.TAKEN
    "PERDIDA" -> DoseStatus.MISSED
    "OMITIDA" -> DoseStatus.SKIPPED
    else -> DoseStatus.CANCELLED
}

fun TomaSalidaDto.toDomain(): DoseItem = DoseItem(
    id = id,
    scheduledAt = programadaEn,
    status = estado.toDoseStatus(),
    takenAt = tomadaEn,
    respondedAt = respondidaEn,
    snoozes = posposiciones,
    snoozedUntil = pospuestaHasta,
)

fun RecetaDetalleDto.toDomain(): PrescriptionDetail = PrescriptionDetail(
    id = id,
    medication = medicamento,
    dose = dosis,
    intervalHours = intervaloHoras,
    durationDays = duracionDias,
    instructions = indicaciones,
    status = estado.toPrescriptionStatus(),
    patientName = paciente.nombre,
    doseCount = conteo.toDomain(),
    adherencePercent = cumplimiento,
    endsAt = finalizaEn,
    doses = tomas.map { it.toDomain() },
)

fun NewPrescription.toDto(): RecetaEntradaDto = RecetaEntradaDto(
    medicamento = medication.trim(),
    dosis = dose.trim(),
    intervaloHoras = intervalHours,
    duracionDias = durationDays,
    indicaciones = instructions?.trim()?.takeIf { it.isNotEmpty() },
    metodoFirma = signatureMethod.apiValue,
)

fun AlertaSalidaDto.toDomain(): DoctorAlert = DoctorAlert(
    id = id,
    patientId = paciente?.id?.takeIf { it.isNotBlank() } ?: pacienteId.orEmpty(),
    patientName = paciente?.nombre?.takeIf { it.isNotBlank() } ?: "Paciente",
    prescriptionId = receta?.id?.takeIf { it.isNotBlank() } ?: recetaId.orEmpty(),
    medication = receta?.medicamento?.takeIf { it.isNotBlank() } ?: medicamento.orEmpty(),
    dose = receta?.dosis?.takeIf { it.isNotBlank() } ?: dosis.orEmpty(),
    missedCount = perdidas,
    createdAt = creadaEn,
    readAt = leidaEn,
)

fun DoctorProfileDto.toDomain(): DoctorProfile = DoctorProfile(
    id = id,
    name = nombre.ifBlank { "Médico" },
    email = email,
    notifyAlerts = preferencias.avisarAlertas,
    notifyNewPatients = preferencias.avisarVinculos,
)