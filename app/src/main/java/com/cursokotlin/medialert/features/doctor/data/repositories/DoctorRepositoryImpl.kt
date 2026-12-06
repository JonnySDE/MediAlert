package com.cursokotlin.medialert.features.doctor.data.repositories

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.network.safeApiCall
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.api.DoctorApi
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.mapper.toDomain
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.mapper.toDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.LogoutEntradaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.PreferenciasEntradaDto
import com.cursokotlin.medialert.features.doctor.data.datasources.remote.models.VerifyPasswordRequestDto
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import javax.inject.Inject
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail


class DoctorRepositoryImpl @Inject constructor(
    private val api: DoctorApi,
) : DoctorRepository {

    override suspend fun getPatients(): AppResult<List<LinkedPatient>> =
        safeApiCall { api.getPatients().map { it.toDomain() } }

    override suspend fun generateLinkCode(): AppResult<LinkCode> =
        safeApiCall { api.generateLinkCode().toDomain() }

    override suspend fun getPatientDetail(patientId: String): AppResult<PatientDetail> =
        safeApiCall { api.getPatientDetail(patientId).toDomain() }

    override suspend fun cancelPrescription(prescriptionId: String): AppResult<PrescriptionSummary> =
        safeApiCall { api.cancelPrescription(prescriptionId).toDomain() }

    override suspend fun getPrescriptionDetail(prescriptionId: String): AppResult<PrescriptionDetail> =
        safeApiCall { api.getPrescriptionDetail(prescriptionId).toDomain() }

    override suspend fun createPrescription(
        patientId: String,
        prescription: NewPrescription,
    ): AppResult<PrescriptionSummary> =
        safeApiCall { api.createPrescription(patientId, prescription.toDto()).toDomain() }

    override suspend fun verifyDoctorPassword(
        email: String,
        password: String,
    ): AppResult<Unit> = safeApiCall {
        api.verifyPassword(VerifyPasswordRequestDto(correo = email, contrasena = password))
        Unit
    }
    override suspend fun getAlerts(): AppResult<List<DoctorAlert>> =
        safeApiCall { api.getAlerts().map { it.toDomain() } }

    override suspend fun markAlertAsRead(alertId: String): AppResult<DoctorAlert> =
        safeApiCall { api.markAlertAsRead(alertId).toDomain() }

    override suspend fun getProfile(): AppResult<DoctorProfile> =
        safeApiCall { api.getProfile().toDomain() }

    override suspend fun updatePreferences(
        notifyAlerts: Boolean?,
        notifyNewPatients: Boolean?,
    ): AppResult<DoctorProfile> = safeApiCall {
        api.updatePreferences(
            PreferenciasEntradaDto(
                avisarAlertas = notifyAlerts,
                avisarVinculos = notifyNewPatients,
            )
        ).toDomain()
    }

    override suspend fun logout(): AppResult<Unit> {
        runCatching { api.logout(LogoutEntradaDto()) }
        // Tu limpieza de SessionManager aquí
        return AppResult.Success(Unit)
    }
}