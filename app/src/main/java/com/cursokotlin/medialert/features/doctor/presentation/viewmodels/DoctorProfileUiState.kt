package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile

data class DoctorProfileUiState(
    val profile: DoctorProfile? = null,
    val unreadAlerts: Int = 0,
    val isLoading: Boolean = true,
    val isLoggingOut: Boolean = false,
    val showAboutDialog: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val errorMessage: String? = null,
    val loggedOut: Boolean = false,
    val sessionExpired: Boolean = false,
)