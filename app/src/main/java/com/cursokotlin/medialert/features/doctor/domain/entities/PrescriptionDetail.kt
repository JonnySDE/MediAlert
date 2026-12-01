package com.cursokotlin.medialert.features.doctor.domain.entities

enum class DoseStatus {
    PENDING,    // PENDIENTE
    DUE_NOW,    // EN_CURSO / AHORA / POSPUESTA
    TAKEN,      // TOMADA
    MISSED,     // PERDIDA
    SKIPPED,    // OMITIDA
    CANCELLED,  // CANCELADA
}

data class DoseItem(
    val id: String,
    val scheduledAt: String,
    val status: DoseStatus,
    val takenAt: String?,
    val respondedAt: String?,
    val snoozes: Int,
    val snoozedUntil: String?,
)

data class PrescriptionDetail(
    val id: String,
    val medication: String,
    val dose: String,
    val intervalHours: Int,
    val durationDays: Int,
    val instructions: String?,
    val status: PrescriptionStatus,
    val patientName: String,
    val doseCount: DoseCount,
    val adherencePercent: Int?,
    val endsAt: String?,
    val doses: List<DoseItem>,
) {
    val canBeCancelled: Boolean
        get() = status == PrescriptionStatus.ACTIVE || status == PrescriptionStatus.PENDING_START
}