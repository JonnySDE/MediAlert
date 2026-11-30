package com.cursokotlin.medialert.features.treatment.presentation.mappers

import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.presentation.models.DoseItemUi
import com.cursokotlin.medialert.features.treatment.presentation.models.DoseKind
import com.cursokotlin.medialert.features.treatment.presentation.models.NextDoseUi
import com.cursokotlin.medialert.features.treatment.presentation.models.TodayContent
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Convierte las tomas del día en textos listos para la pantalla Hoy.
 * Es código puro (sin Android), así se puede probar con pruebas unitarias.
 */
object TodayFormatter {

    private val spanish = Locale("es", "MX")
    private val hourFormat = DateTimeFormatter.ofPattern("hh:mm", spanish)
    private val amPmFormat = DateTimeFormatter.ofPattern("a", Locale.US)
    private val dateFormat = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", spanish)

    /** Inicio y fin del día local en milisegundos UTC: [inicio, fin). */
    fun dayRange(nowMillis: Long, zone: ZoneId): Pair<Long, Long> {
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return start to end
    }

    fun build(doses: List<Dose>, nowMillis: Long, zone: ZoneId): TodayContent {
        val sorted = doses.sortedBy { it.scheduledAtMillis }
        val next = sorted
            .filter { it.status == DoseStatus.PENDING && it.responseDeadlineMillis >= nowMillis }
            .minByOrNull { it.effectiveTime() }

        return TodayContent(
            dateLabel = dateLabel(nowMillis, zone),
            doses = sorted.map { it.toItem(nowMillis, zone) },
            nextDose = next?.toNextDose(nowMillis, zone),
            takenCount = sorted.count { it.status == DoseStatus.TAKEN },
            totalCount = sorted.size,
        )
    }

    fun dateLabel(nowMillis: Long, zone: ZoneId): String =
        Instant.ofEpochMilli(nowMillis).atZone(zone).format(dateFormat)
            .replaceFirstChar { it.titlecase(spanish) }

    private fun Dose.effectiveTime(): Long = postponedUntilMillis ?: scheduledAtMillis

    private fun Dose.kind(nowMillis: Long): DoseKind = when (status) {
        DoseStatus.TAKEN -> DoseKind.TAKEN
        DoseStatus.SKIPPED -> DoseKind.SKIPPED
        DoseStatus.MISSED, DoseStatus.CANCELLED -> DoseKind.MISSED
        DoseStatus.PENDING -> when {
            nowMillis > responseDeadlineMillis -> DoseKind.MISSED
            postponedUntilMillis != null && postponedUntilMillis > nowMillis -> DoseKind.POSTPONED
            nowMillis >= scheduledAtMillis -> DoseKind.NOW
            else -> DoseKind.UPCOMING
        }
    }

    private fun Dose.toItem(nowMillis: Long, zone: ZoneId): DoseItemUi {
        val kind = kind(nowMillis)
        val (label, detail) = when (kind) {
            DoseKind.TAKEN -> "Tomada" to "Confirmada a las ${takenAtMillis?.let { clock(it, zone) } ?: "--"}"
            DoseKind.SKIPPED -> "Omitida" to "Decidiste no tomarla"
            DoseKind.MISSED -> "Perdida" to "Sin respuesta en 2 horas"
            DoseKind.NOW -> "Ahora" to "Toca para responder"
            DoseKind.POSTPONED -> "Pospuesta" to "Te recordamos a las ${clock(postponedUntilMillis!!, zone)}"
            DoseKind.UPCOMING -> "Pendiente" to "Programada"
        }
        return DoseItemUi(
            id = id,
            time = Instant.ofEpochMilli(scheduledAtMillis).atZone(zone).format(hourFormat),
            amPm = Instant.ofEpochMilli(scheduledAtMillis).atZone(zone).format(amPmFormat),
            title = "$medication · $dose",
            subtitle = if (pendingSync) "$detail · se enviará al volver la red" else detail,
            statusLabel = label,
            kind = kind,
        )
    }

    private fun Dose.toNextDose(nowMillis: Long, zone: ZoneId): NextDoseUi {
        // La API acepta respuestas desde la tolerancia antes de la toma hasta su límite
        val tolerance = responseDeadlineMillis - scheduledAtMillis
        val isNow = nowMillis >= scheduledAtMillis
        return NextDoseUi(
            id = id,
            headline = "${if (isNow) "AHORA" else "PRÓXIMA"} · ${clock(effectiveTime(), zone)}",
            relative = relative(effectiveTime() - nowMillis),
            title = "$medication · $dose",
            detail = listOfNotNull(dose, instructions).joinToString(" · "),
            canAnswer = nowMillis >= scheduledAtMillis - tolerance && !pendingSync,
            canPostpone = postponements < maxPostponements,
        )
    }

    /** "02:00 PM" */
    fun clock(millis: Long, zone: ZoneId): String {
        val time = Instant.ofEpochMilli(millis).atZone(zone)
        return "${time.format(hourFormat)} ${time.format(amPmFormat)}"
    }

    /** "en 5 min", "en 2 h 10 min", "hace 3 min", "ahora". */
    fun relative(diffMillis: Long): String {
        val minutes = Math.abs(diffMillis) / 60_000
        if (minutes == 0L) return "ahora"
        val hours = minutes / 60
        val rest = minutes % 60
        val text = when {
            hours == 0L -> "$minutes min"
            rest == 0L -> "$hours h"
            else -> "$hours h $rest min"
        }
        return if (diffMillis > 0) "en $text" else "hace $text"
    }
}
