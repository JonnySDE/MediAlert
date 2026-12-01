package com.cursokotlin.medialert.features.doctor.domain.entities

enum class SignatureMethod(val apiValue: String) {
    FINGERPRINT("HUELLA"),
    PASSWORD("CREDENCIAL_DISPOSITIVO"),
}

data class NewPrescription(
    val medication: String,
    val dose: String,
    val intervalHours: Int,
    val durationDays: Int,
    val instructions: String?,
    val signatureMethod: SignatureMethod,
)