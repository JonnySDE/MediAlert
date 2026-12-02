package com.cursokotlin.medialert.features.doctor.domain.entities

data class DoctorAlert(
    val id: String,
    val patientId: String,
    val patientName: String,
    val prescriptionId: String,
    val medication: String,
    val dose: String,
    val missedCount: Int,
    val createdAt: String,
    val readAt: String?,
) {
    val isUnread: Boolean get() = readAt == null
}