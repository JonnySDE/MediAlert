package com.cursokotlin.medialert.features.mydoctors.domain.entities

/** Médico vinculado con el paciente y los tratamientos que tiene activos con él. */
data class LinkedDoctor(
    val id: String,
    val name: String,
    val email: String,
    /** No todos los médicos registran teléfono. */
    val phone: String?,
    val linkedAtMillis: Long,
    val treatments: List<DoctorTreatment>,
)

data class DoctorTreatment(
    val prescriptionId: String,
    val medication: String,
    val dose: String,
    val inProgress: Boolean,
)
