package com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models.DoctorTreatmentDto
import com.cursokotlin.medialert.features.mydoctors.data.datasources.remote.models.LinkedDoctorDto
import com.cursokotlin.medialert.features.mydoctors.domain.entities.DoctorTreatment
import com.cursokotlin.medialert.features.mydoctors.domain.entities.LinkedDoctor
import java.time.OffsetDateTime

private const val EN_CURSO = "EN_CURSO"

fun LinkedDoctorDto.toDomain() = LinkedDoctor(
    id = id,
    name = nombre,
    email = email,
    phone = telefono?.takeIf { it.isNotBlank() },
    linkedAtMillis = OffsetDateTime.parse(vinculadoEn).toInstant().toEpochMilli(),
    treatments = tratamientosActivos.map { it.toDomain() },
)

private fun DoctorTreatmentDto.toDomain() = DoctorTreatment(
    prescriptionId = id,
    medication = medicamento,
    dose = dosis,
    inProgress = estado == EN_CURSO,
)
