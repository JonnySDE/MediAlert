package com.cursokotlin.medialert.features.treatment.domain.entities

/** Cumplimiento = tomadas / (tomadas + omitidas + perdidas). Igual que en la API. */
data class Adherence(
    val percentage: Int?,
    val taken: Int,
    val skipped: Int,
    val missed: Int,
    val resolved: Int,
) {
    companion object {
        fun of(taken: Int, skipped: Int, missed: Int): Adherence {
            val resolved = taken + skipped + missed
            // Math.rint redondea los empates al par, igual que round() de Python en la API
            val percentage = if (resolved == 0) null else Math.rint(taken * 100.0 / resolved).toInt()
            return Adherence(percentage, taken, skipped, missed, resolved)
        }
    }
}
