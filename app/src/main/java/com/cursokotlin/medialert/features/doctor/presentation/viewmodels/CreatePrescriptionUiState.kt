package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

enum class CreatePrescriptionStep {
    FORM,
    SIGN,
}

data class CreatePrescriptionUiState(
    val patientName: String = "",
    val step: CreatePrescriptionStep = CreatePrescriptionStep.FORM,
    val medication: String = "",
    val dose: String = "",
    val intervalHours: Int = 8,
    val durationDays: Int = 5,
    val instructions: String = "",
    val formError: String? = null,
    val isSubmitting: Boolean = false,
    val signError: String? = null,
    val showPasswordDialog: Boolean = false,
    val doctorEmail: String = "",
    val doctorPassword: String = "",
    val passwordError: String? = null,
    val isVerifyingPassword: Boolean = false,
    val createdSuccessfully: Boolean = false,
    val sessionExpired: Boolean = false,
) {
    val estimatedTotalDoses: Int
        get() = durationDays * (24 / intervalHours)
}