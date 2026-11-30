package com.cursokotlin.medialert.features.treatment.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.DoseEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PrescriptionEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.DoseDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.PrescriptionDto
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus
import java.time.OffsetDateTime

/** "2026-11-26T14:00:00Z" o con microsegundos → milisegundos epoch UTC. */
fun String.isoToMillis(): Long = OffsetDateTime.parse(this).toInstant().toEpochMilli()

private fun String?.isoToMillisOrNull(): Long? = this?.isoToMillis()

fun String.toPrescriptionStatus(): PrescriptionStatus = when (this) {
    "POR_INICIAR" -> PrescriptionStatus.PENDING_START
    "EN_CURSO" -> PrescriptionStatus.IN_PROGRESS
    "FINALIZADA" -> PrescriptionStatus.FINISHED
    "CANCELADA" -> PrescriptionStatus.CANCELLED
    else -> throw IllegalArgumentException("Estado de receta desconocido: $this")
}

fun String.toDoseStatus(): DoseStatus = when (this) {
    "PENDIENTE" -> DoseStatus.PENDING
    "TOMADA" -> DoseStatus.TAKEN
    "OMITIDA" -> DoseStatus.SKIPPED
    "PERDIDA" -> DoseStatus.MISSED
    "CANCELADA" -> DoseStatus.CANCELLED
    else -> throw IllegalArgumentException("Estado de toma desconocido: $this")
}

fun PrescriptionDto.toEntity(): PrescriptionEntity = PrescriptionEntity(
    id = id,
    medication = medicamento,
    dose = dosis,
    intervalHours = intervaloHoras,
    durationDays = duracionDias,
    instructions = indicaciones,
    status = estado.toPrescriptionStatus().name,
    doctorName = medico.nombre,
    totalDoses = conteo.total,
    createdAtMillis = creadaEn.isoToMillis(),
    startedAtMillis = iniciadaEn.isoToMillisOrNull(),
    endsAtMillis = finalizaEn.isoToMillisOrNull(),
    finishedAtMillis = finalizadaEn.isoToMillisOrNull(),
    cancelledAtMillis = canceladaEn.isoToMillisOrNull(),
    updatedAtMillis = actualizadaEn.isoToMillis(),
)

fun DoseDto.toEntity(): DoseEntity = DoseEntity(
    id = id,
    prescriptionId = recetaId,
    medication = medicamento,
    dose = dosis,
    instructions = indicaciones,
    scheduledAtMillis = programadaEn.isoToMillis(),
    status = estado.toDoseStatus().name,
    takenAtMillis = tomadaEn.isoToMillisOrNull(),
    postponements = posposiciones,
    maxPostponements = maxPosposiciones,
    postponedUntilMillis = pospuestaHasta.isoToMillisOrNull(),
    responseDeadlineMillis = limiteRespuesta.isoToMillis(),
    pendingSync = false,
    updatedAtMillis = actualizadaEn.isoToMillis(),
)
