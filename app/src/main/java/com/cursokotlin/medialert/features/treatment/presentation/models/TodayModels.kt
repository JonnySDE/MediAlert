package com.cursokotlin.medialert.features.treatment.presentation.models

/** Cómo se ve una toma en la línea de tiempo de Hoy. */
enum class DoseKind { TAKEN, SKIPPED, MISSED, NOW, POSTPONED, UPCOMING }

data class DoseItemUi(
    val id: String,
    /** "08:00" */
    val time: String,
    /** "AM" o "PM" */
    val amPm: String,
    /** "Amoxicilina · 500 mg" */
    val title: String,
    /** "Confirmada a las 08:03 AM", "Toca para responder"… */
    val subtitle: String,
    /** "Tomada", "Ahora", "Pendiente"… */
    val statusLabel: String,
    val kind: DoseKind,
)

/** La toma destacada arriba de la pantalla, con sus botones. */
data class NextDoseUi(
    val id: String,
    /** "AHORA · 02:00 PM" o "PRÓXIMA · 10:00 PM" */
    val headline: String,
    /** "en 5 min", "hace 10 min" */
    val relative: String,
    val title: String,
    /** "1 cápsula · Tomar después de comer" */
    val detail: String,
    /** Solo se puede responder dentro de la ventana de tolerancia de la toma. */
    val canAnswer: Boolean,
    val canPostpone: Boolean,
)

/** Lo que se calcula a partir de las tomas guardadas y la hora actual. */
data class TodayContent(
    /** "Jueves 19 de noviembre" */
    val dateLabel: String,
    val doses: List<DoseItemUi>,
    val nextDose: NextDoseUi?,
    val takenCount: Int,
    val totalCount: Int,
)
