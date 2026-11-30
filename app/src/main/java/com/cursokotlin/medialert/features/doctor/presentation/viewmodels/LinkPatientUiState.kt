package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

data class LinkPatientUiState(
    val code: String? = null,
    val remainingSeconds: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false,
) {
    val isExpired: Boolean get() = code != null && remainingSeconds <= 0

    val formattedTime: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}