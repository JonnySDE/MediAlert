package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail

data class PrescriptionDetailUiState(
    val detail: PrescriptionDetail? = null,
    val isLoading: Boolean = true,
    val isCancelling: Boolean = false,
    val showCancelDialog: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val sessionExpired: Boolean = false,
)