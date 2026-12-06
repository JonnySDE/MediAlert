package com.cursokotlin.medialert.core.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable data object Login : Route
    @Serializable data object Register : Route
    @Serializable data object Permissions : Route
    @Serializable data object PatientHome : Route
    @Serializable data object DoctorHome : Route
    @Serializable data object LinkPatient : Route
    @Serializable
    data class PatientDetail(val patientId: String) : Route

    @Serializable
    data class PrescriptionDetail(val prescriptionId: String) : Route

    @Serializable
    data class CreatePrescription(val patientId: String, val patientName: String) : Route
    @Serializable
    data object DoctorAlerts : Route

    @Serializable
    data object DoctorProfile : Route

}


