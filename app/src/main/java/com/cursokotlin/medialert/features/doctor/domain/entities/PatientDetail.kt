package com.cursokotlin.medialert.features.doctor.domain.entities

enum class PrescriptionStatus {
    PENDING_START, // POR_INICIAR
    ACTIVE,        // ACTIVA / EN_CURSO
    FINISHED,      // FINALIZADA
    CANCELLED,     // CANCELADA
}

data class DoseCount(
    val total: Int,
    val taken: Int,
    val skipped: Int,
    val missed: Int,
    val pending: Int,
    val cancelled: Int,
) {
    val resolved: Int get() = taken + skipped + missed
}

data class PrescriptionSummary(
    val id: String,
    val medication: String,
    val dose: String,
    val intervalHours: Int,
    val durationDays: Int,
    val instructions: String?,
    val status: PrescriptionStatus,
    val doseCount: DoseCount,
    val adherencePercent: Int?,
)

data class PatientDetail(
    val id: String,
    val name: String,
    val email: String,
    val linkedAt: String,
    val adherencePercent: Int?,
    val doseCount: DoseCount,
    val prescriptions: List<PrescriptionSummary>,
) {
    val activePrescriptions: List<PrescriptionSummary>
        get() = prescriptions.filter {
            it.status == PrescriptionStatus.ACTIVE || it.status == PrescriptionStatus.PENDING_START
        }
}