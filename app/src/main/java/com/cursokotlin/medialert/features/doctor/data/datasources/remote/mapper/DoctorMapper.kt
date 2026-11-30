package com.cursokotlin.medialert.features.doctor.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.ConteoTomasDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.LinkCodeDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PacienteDetalleDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PatientSummaryDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.RecetaSalidaDto
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseCount
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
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
    email = correo,
    linkedAt = vinculadoEn,
    adherencePercent = cumplimiento,
    doseCount = conteo.toDomain(),
    prescriptions = recetas.map { it.toDomain() },
)