package com.cursokotlin.medialert.features.doctor.domain.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary

interface DoctorRepository {
    suspend fun getPatients(): AppResult<List<LinkedPatient>>
    suspend fun generateLinkCode(): AppResult<LinkCode>
    suspend fun getPatientDetail(patientId: String): AppResult<PatientDetail>
    suspend fun cancelPrescription(prescriptionId: String): AppResult<PrescriptionSummary>
    suspend fun getPrescriptionDetail(prescriptionId: String): AppResult<PrescriptionDetail>

    suspend fun createPrescription(
        patientId: String,
        prescription: NewPrescription,
    ): AppResult<PrescriptionSummary>

    suspend fun verifyDoctorPassword(
        email: String,
        password: String,
    ): AppResult<Unit>

    suspend fun getAlerts(): AppResult<List<DoctorAlert>>
    suspend fun markAlertAsRead(alertId: String): AppResult<DoctorAlert>
    suspend fun getProfile(): AppResult<DoctorProfile>
    suspend fun logout(): AppResult<Unit>

    suspend fun updatePreferences(
        notifyAlerts: Boolean? = null,
        notifyNewPatients: Boolean? = null,
    ): AppResult<DoctorProfile>
}