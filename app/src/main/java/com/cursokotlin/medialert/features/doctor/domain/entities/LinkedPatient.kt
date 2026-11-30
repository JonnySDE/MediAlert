package com.cursokotlin.medialert.features.doctor.domain.entities

data class LinkedPatient(
    val id: String,
    val name: String,
    val email: String,
    val linkedAt: String,
    val activePrescriptions: Int,
    val mainMedication: String?,
    val adherencePercent: Int?,
    val consecutiveMissedDoses: Int,
    val postponedDoses: Int,
    val unreadAlerts: Int,
    val unreadConsultations: Int,
) {
    val initials: String
        get() = name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }

    val priorityScore: Int
        get() = when {
            consecutiveMissedDoses > 0 -> 300 + consecutiveMissedDoses * 10
            postponedDoses > 0 -> 200 + postponedDoses * 5
            adherencePercent != null && adherencePercent < 80 -> 100 + (100 - adherencePercent)
            else -> 0
        }
}