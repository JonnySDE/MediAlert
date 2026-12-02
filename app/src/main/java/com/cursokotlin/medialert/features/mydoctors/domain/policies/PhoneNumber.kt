package com.cursokotlin.medialert.features.mydoctors.domain.policies

object PhoneNumber {

    private const val MEXICO = "52"
    private const val LOCAL_DIGITS = 10

    /** WhatsApp pide el número con lada de país y sin signos. Los de 10 dígitos se toman como de México. */
    fun forWhatsApp(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return if (digits.length == LOCAL_DIGITS) MEXICO + digits else digits
    }
}
