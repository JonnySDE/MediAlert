package com.cursokotlin.medialert.features.doctor.domain.entities

data class DoctorProfile(
    val id: String,
    val name: String,
    val email: String,
    val notifyAlerts: Boolean = true,
    val notifyNewPatients: Boolean = true,
) {
    val initials: String
        get() = name
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() && !it.equals("Dr.", ignoreCase = true) && !it.equals("Dra.", ignoreCase = true) }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "DR" }
}