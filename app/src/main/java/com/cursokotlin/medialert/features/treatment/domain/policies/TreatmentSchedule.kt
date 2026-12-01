package com.cursokotlin.medialert.features.treatment.domain.policies

/** Calcula el horario de un tratamiento igual que la API, para mostrar la vista previa antes de iniciarlo. */
object TreatmentSchedule {

    private const val HOUR_MS = 3_600_000L
    private const val DAY_MS = 24 * HOUR_MS

    /** Total de tomas: días × 24 ÷ intervalo (por ejemplo, 5 días cada 8 h = 15 tomas). */
    fun totalDoses(durationDays: Int, intervalHours: Int): Int = durationDays * 24 / intervalHours

    /** Horas de las tomas que caen en las primeras 24 horas del tratamiento. */
    fun firstDay(firstDoseMillis: Long, intervalHours: Int, totalDoses: Int): List<Long> =
        (0 until totalDoses)
            .map { firstDoseMillis + it * intervalHours * HOUR_MS }
            .takeWhile { it < firstDoseMillis + DAY_MS }

    /** Hora de la última toma. */
    fun lastDose(firstDoseMillis: Long, intervalHours: Int, totalDoses: Int): Long =
        firstDoseMillis + (totalDoses - 1).coerceAtLeast(0) * intervalHours * HOUR_MS
}
