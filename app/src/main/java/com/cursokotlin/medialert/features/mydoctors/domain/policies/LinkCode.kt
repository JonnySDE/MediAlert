package com.cursokotlin.medialert.features.mydoctors.domain.policies

/** Código de vinculación que genera el médico: MED- y 4 números. */
object LinkCode {

    const val DIGITS = 4
    private val typed = Regex("(?:MED-?)?(\\d{$DIGITS})")
    private val scanned = Regex("MED-\\d{$DIGITS}")

    /** Acepta "8492", "med-8492" o "MED 8492". Devuelve "MED-8492" o null si no es un código. */
    fun fromTyped(text: String): String? {
        val clean = text.uppercase().filterNot { it.isWhitespace() }
        return typed.matchEntire(clean)?.let { "MED-${it.groupValues[1]}" }
    }

    /** El QR debe traer el código completo, para no confundirlo con el de otra aplicación. */
    fun fromQr(text: String): String? = text.trim().uppercase().takeIf { scanned.matches(it) }
}
