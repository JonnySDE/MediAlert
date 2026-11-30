package com.cursokotlin.medialert.features.doctor.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.LinkCodeDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PatientSummaryDto
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient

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