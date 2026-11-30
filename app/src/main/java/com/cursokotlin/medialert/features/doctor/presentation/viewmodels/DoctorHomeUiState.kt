package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient

data class DoctorHomeUiState(
    val doctorName: String = "Panel médico",
    val patients: List<LinkedPatient> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false,
) {
    val totalPatients: Int get() = patients.size
    val totalActivePrescriptions: Int get() = patients.sumOf { it.activePrescriptions }
    val totalUnreadAlerts: Int get() = patients.sumOf { it.unreadAlerts }

    val filteredPatients: List<LinkedPatient>
        get() = if (searchQuery.isBlank()) {
            patients
        } else {
            val q = searchQuery.trim().lowercase()
            patients.filter {
                it.name.lowercase().contains(q) ||
                        (it.mainMedication?.lowercase()?.contains(q) == true)
            }
        }
}