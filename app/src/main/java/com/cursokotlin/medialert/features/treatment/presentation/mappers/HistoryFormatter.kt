package com.cursokotlin.medialert.features.treatment.presentation.mappers

import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Tarjeta de un tratamiento que ya terminó o se canceló. */
data class PastTreatmentUi(
    val id: String,
    /** "Amoxicilina · 500 mg" */
    val title: String,
    val cancelled: Boolean,
    /** "Concluyó el 12 nov · Dr. Carlos Méndez" */
    val detail: String,
    /** "100%" o null si no hubo tomas resueltas */
    val adherenceLabel: String?,
    /** "21 de 21 tomas" */
    val dosesLabel: String,
)

/** Una toma ya respondida (o perdida) en el registro. */
data class DoseLogUi(
    val id: String,
    val title: String,
    /** "08:00 AM" */
    val time: String,
    /** "Tomada a las 08:03 AM", "Omitida", "No se respondió" */
    val detail: String,
    val status: DoseStatus,
)

/** Las tomas de un día: "HOY · 19 NOV". */
data class DoseDayUi(val label: String, val doses: List<DoseLogUi>)

/** Anillo de cumplimiento de arriba. */
data class AdherenceUi(
    /** "92%" o "—" */
    val percentageLabel: String,
    /** De 0 a 1, para dibujar el anillo */
    val fraction: Float,
    /** "48 de 52 tomas resueltas" */
    val summary: String,
    val taken: Int,
    val skipped: Int,
    val missed: Int,
)

/** Textos de la pantalla Historial. Código puro, se prueba sin Android. */
object HistoryFormatter {

    private val spanish = Locale("es", "MX")
    private val shortDate = DateTimeFormatter.ofPattern("d MMM", spanish)

    fun adherence(a: Adherence): AdherenceUi = AdherenceUi(
        percentageLabel = a.percentage?.let { "$it%" } ?: "—",
        fraction = (a.percentage ?: 0) / 100f,
        summary = "${a.taken} de ${a.resolved} tomas resueltas",
        taken = a.taken,
        skipped = a.skipped,
        missed = a.missed,
    )

    fun treatment(p: Prescription, zone: ZoneId): PastTreatmentUi {
        val cancelled = p.status == PrescriptionStatus.CANCELLED
        val endMillis = if (cancelled) p.cancelledAtMillis else p.finishedAtMillis ?: p.endsAtMillis
        val verb = if (cancelled) "Cancelada el" else "Concluyó el"
        val date = endMillis?.let { "$verb ${date(it, zone)} · " }.orEmpty()
        return PastTreatmentUi(
            id = p.id,
            title = "${p.medication} · ${p.dose}",
            cancelled = cancelled,
            detail = date + p.doctorName,
            adherenceLabel = p.adherence?.let { "$it%" },
            dosesLabel = "${p.takenDoses} de ${p.totalDoses} tomas",
        )
    }

    /** Tomas ya resueltas agrupadas por día, de la más reciente a la más antigua. */
    fun doseLog(doses: List<Dose>, nowMillis: Long, zone: ZoneId): List<DoseDayUi> {
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        return doses
            .filter { it.status == DoseStatus.TAKEN || it.status == DoseStatus.SKIPPED || it.status == DoseStatus.MISSED }
            .sortedByDescending { it.scheduledAtMillis }
            .groupBy { Instant.ofEpochMilli(it.scheduledAtMillis).atZone(zone).toLocalDate() }
            .map { (day, list) -> DoseDayUi(dayLabel(day, today), list.map { log(it, zone) }) }
    }

    private fun log(d: Dose, zone: ZoneId) = DoseLogUi(
        id = d.id,
        title = "${d.medication} · ${d.dose}",
        time = TodayFormatter.clock(d.scheduledAtMillis, zone),
        detail = when (d.status) {
            DoseStatus.TAKEN -> d.takenAtMillis?.let { "Tomada a las ${TodayFormatter.clock(it, zone)}" } ?: "Tomada"
            DoseStatus.SKIPPED -> "Omitida"
            else -> "No se respondió a tiempo"
        },
        status = d.status,
    )

    private fun dayLabel(day: LocalDate, today: LocalDate): String {
        val prefix = when (day) {
            today -> "HOY · "
            today.minusDays(1) -> "AYER · "
            else -> ""
        }
        return (prefix + day.format(shortDate).trimEnd('.')).uppercase(spanish)
    }

    private fun date(millis: Long, zone: ZoneId): String =
        Instant.ofEpochMilli(millis).atZone(zone).format(shortDate).trimEnd('.')
}
