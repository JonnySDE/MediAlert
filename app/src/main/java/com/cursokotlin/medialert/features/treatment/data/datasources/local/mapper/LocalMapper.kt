package com.cursokotlin.medialert.features.treatment.data.datasources.local.mapper

import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.DoseEntity
import com.cursokotlin.medialert.features.treatment.data.datasources.local.entities.PrescriptionWithCounts
import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus

fun PrescriptionWithCounts.toDomain(): Prescription = Prescription(
    id = prescription.id,
    medication = prescription.medication,
    dose = prescription.dose,
    intervalHours = prescription.intervalHours,
    durationDays = prescription.durationDays,
    instructions = prescription.instructions,
    status = PrescriptionStatus.valueOf(prescription.status),
    doctorName = prescription.doctorName,
    totalDoses = prescription.totalDoses,
    takenDoses = takenDoses,
    skippedDoses = skippedDoses,
    missedDoses = missedDoses,
    adherence = Adherence.of(takenDoses, skippedDoses, missedDoses).percentage,
    createdAtMillis = prescription.createdAtMillis,
    startedAtMillis = prescription.startedAtMillis,
    endsAtMillis = prescription.endsAtMillis,
    finishedAtMillis = prescription.finishedAtMillis,
    cancelledAtMillis = prescription.cancelledAtMillis,
)

/** Para guardar en Room una toma que el paciente acaba de responder. */
fun Dose.toEntity(updatedAtMillis: Long): DoseEntity = DoseEntity(
    id = id,
    prescriptionId = prescriptionId,
    medication = medication,
    dose = dose,
    instructions = instructions,
    scheduledAtMillis = scheduledAtMillis,
    status = status.name,
    takenAtMillis = takenAtMillis,
    postponements = postponements,
    maxPostponements = maxPostponements,
    postponedUntilMillis = postponedUntilMillis,
    responseDeadlineMillis = responseDeadlineMillis,
    pendingSync = pendingSync,
    updatedAtMillis = updatedAtMillis,
)

fun DoseEntity.toDomain(): Dose = Dose(
    id = id,
    prescriptionId = prescriptionId,
    medication = medication,
    dose = dose,
    instructions = instructions,
    scheduledAtMillis = scheduledAtMillis,
    status = DoseStatus.valueOf(status),
    takenAtMillis = takenAtMillis,
    postponements = postponements,
    maxPostponements = maxPostponements,
    postponedUntilMillis = postponedUntilMillis,
    responseDeadlineMillis = responseDeadlineMillis,
    pendingSync = pendingSync,
)
