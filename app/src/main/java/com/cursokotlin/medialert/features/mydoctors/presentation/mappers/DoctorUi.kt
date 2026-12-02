package com.cursokotlin.medialert.features.mydoctors.presentation.mappers

import com.cursokotlin.medialert.features.mydoctors.domain.entities.LinkedDoctor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DoctorUi(
    val id: String,
    val name: String,
    /** "CM" para "Dr. Carlos Méndez" */
    val initials: String,
    val email: String,
    val phone: String?,
    /** "Vínculo desde el 12 de noviembre" */
    val linkedLabel: String,
    val treatments: List<DoctorTreatmentUi>,
)

data class DoctorTreatmentUi(
    val prescriptionId: String,
    /** "Amoxicilina · 500 mg" */
    val title: String,
    /** "En curso" o "Por iniciar" */
    val status: String,
)

private val linkedDate = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale("es", "MX"))

fun LinkedDoctor.toUi(zone: ZoneId) = DoctorUi(
    id = id,
    name = name,
    initials = initials(name),
    email = email,
    phone = phone,
    linkedLabel = "Vínculo desde el ${Instant.ofEpochMilli(linkedAtMillis).atZone(zone).format(linkedDate)}",
    treatments = treatments.map {
        DoctorTreatmentUi(it.prescriptionId, "${it.medication} · ${it.dose}", if (it.inProgress) "En curso" else "Por iniciar")
    },
)

/** Las dos primeras iniciales, sin contar títulos como "Dr." o "Dra.". */
internal fun initials(name: String): String = name.split(" ")
    .filter { it.isNotBlank() && !it.endsWith(".") }
    .take(2)
    .joinToString("") { it.first().uppercase() }
