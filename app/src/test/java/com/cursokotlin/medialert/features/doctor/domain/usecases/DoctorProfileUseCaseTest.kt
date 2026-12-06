package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class DoctorProfileUseCaseTest {

    private class FakeDoctorRepository(
        private val profileResult: AppResult<DoctorProfile> = AppResult.Failure(AppError.Unknown),
        private val updatePreferencesResult: AppResult<DoctorProfile> = AppResult.Failure(AppError.Unknown),
        private val logoutResult: AppResult<Unit> = AppResult.Success(Unit),
    ) : DoctorRepository {
        override suspend fun getPatients(): AppResult<List<LinkedPatient>> = AppResult.Success(emptyList())
        override suspend fun generateLinkCode(): AppResult<LinkCode> = AppResult.Failure(AppError.Unknown)
        override suspend fun getPatientDetail(patientId: String): AppResult<PatientDetail> = AppResult.Failure(AppError.Unknown)
        override suspend fun cancelPrescription(prescriptionId: String): AppResult<PrescriptionSummary> = AppResult.Failure(AppError.Unknown)
        override suspend fun getPrescriptionDetail(prescriptionId: String): AppResult<PrescriptionDetail> = AppResult.Failure(AppError.Unknown)
        override suspend fun createPrescription(patientId: String, prescription: NewPrescription): AppResult<PrescriptionSummary> = AppResult.Failure(AppError.Unknown)
        override suspend fun verifyDoctorPassword(email: String, password: String): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun getAlerts(): AppResult<List<DoctorAlert>> = AppResult.Success(emptyList())
        override suspend fun markAlertAsRead(alertId: String): AppResult<DoctorAlert> = AppResult.Failure(AppError.Unknown)
        override suspend fun getProfile(): AppResult<DoctorProfile> = profileResult
        override suspend fun updatePreferences(notifyAlerts: Boolean?, notifyNewPatients: Boolean?): AppResult<DoctorProfile> = updatePreferencesResult
        override suspend fun logout(): AppResult<Unit> = logoutResult
    }

    @Test
    fun `obtiene perfil del medico e iniciales sin prefijo Dr`() = runBlocking {
        val expected = DoctorProfile(
            id = "doc-1",
            name = "Dr. Carlos Méndez",
            email = "carlos@medialert.com",
            notifyAlerts = true,
            notifyNewPatients = true,
        )
        val useCase = GetDoctorProfileUseCase(FakeDoctorRepository(profileResult = AppResult.Success(expected)))

        val result = useCase()

        assertEquals(AppResult.Success(expected), result)
        assertEquals("CM", expected.initials)
    }

    @Test
    fun `actualiza preferencias de notificaciones del medico`() = runBlocking {
        val updated = DoctorProfile(
            id = "doc-1",
            name = "Dr. Carlos Méndez",
            email = "carlos@medialert.com",
            notifyAlerts = false,
            notifyNewPatients = true,
        )
        val useCase = UpdateDoctorPreferencesUseCase(
            FakeDoctorRepository(updatePreferencesResult = AppResult.Success(updated))
        )

        val result = useCase(notifyAlerts = false)

        assertEquals(AppResult.Success(updated), result)
    }

    @Test
    fun `cierra sesion del medico sin errores`() = runBlocking {
        val useCase = LogoutDoctorUseCase(FakeDoctorRepository(logoutResult = AppResult.Success(Unit)))

        val result = useCase()

        assertEquals(AppResult.Success(Unit), result)
    }
}