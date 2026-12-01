package com.cursokotlin.medialert.features.treatment.presentation.mappers

import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Tarjeta de una receta en Mis recetas. */
data class PrescriptionCardUi(
    val id: String,
    /** "Ibuprofeno · 400 mg (1 tableta)" */
    val title: String,
    /** "Cada 8 h · 5 días · 15 tomas" */
    val schedule: String,
    /** "Dr. Carlos Méndez · recibida el 26 nov" */
    val doctor: String,
    val instructions: String?,
    val pendingStart: Boolean,
    val progress: Float,
    /** "18 de 21 tomas" */
    val progressLabel: String,
    /** "Termina el 24 nov a las 12:00 AM" */
    val endLabel: String?,
)

object PrescriptionFormatter {

    private val spanish = Locale("es", "MX")
    private val shortDate = DateTimeFormatter.ofPattern("d MMM", spanish)

    fun card(p: Prescription, zone: ZoneId): PrescriptionCardUi {
        val pendingStart = p.status == PrescriptionStatus.PENDING_START
        val resolved = p.takenDoses + p.skippedDoses + p.missedDoses
        return PrescriptionCardUi(
            id = p.id,
            title = "${p.medication} · ${p.dose}",
            schedule = "Cada ${p.intervalHours} h · ${p.durationDays} ${if (p.durationDays == 1) "día" else "días"} · ${p.totalDoses} tomas",
            doctor = "${p.doctorName} · recibida el ${date(p.createdAtMillis, zone)}",
            instructions = p.instructions,
            pendingStart = pendingStart,
            progress = if (p.totalDoses == 0) 0f else resolved.toFloat() / p.totalDoses,
            progressLabel = "${p.takenDoses} de ${p.totalDoses} tomas",
            endLabel = p.endsAtMillis?.let { "Termina el ${date(it, zone)} a las ${TodayFormatter.clock(it, zone)}" },
        )
    }

    private fun date(millis: Long, zone: ZoneId): String = Instant.ofEpochMilli(millis).atZone(zone).format(shortDate).trimEnd('.')
}
