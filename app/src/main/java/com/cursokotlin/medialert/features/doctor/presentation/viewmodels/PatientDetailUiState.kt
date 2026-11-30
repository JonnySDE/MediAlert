package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary

data class PatientDetailUiState(
    val patient: PatientDetail? = null,
    val isLoading: Boolean = true,
    val isCancelling: Boolean = false,
    val prescriptionToCancel: PrescriptionSummary? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val sessionExpired: Boolean = false,
)