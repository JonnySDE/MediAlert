package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.session.SessionCleaner
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User
import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import com.cursokotlin.medialert.features.auth.domain.repositories.SessionUser
import com.cursokotlin.medialert.features.auth.domain.usecases.LogoutUseCase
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
import org.junit.Assert.assertTrue
import org.junit.Test

class DoctorProfileUseCaseTest {

    private class FakeDoctorRepository(
        private val profileResult: AppResult<DoctorProfile> = AppResult.Failure(AppError.Unknown),
        private val updatePreferencesResult: AppResult<DoctorProfile> = AppResult.Failure(AppError.Unknown),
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

    /** Registra si se cerró la sesión; lo demás no se usa aquí. */
    private class FakeAuthRepository : AuthRepository {
        var loggedOut = false
        override suspend fun login(email: String, password: String, role: Role): AppResult<User> = AppResult.Failure(AppError.Unknown)
        override suspend fun logout() { loggedOut = true }
        override suspend fun currentUser(): SessionUser? = null
        override suspend fun register(name: String, email: String, password: String): AppResult<User> = AppResult.Failure(AppError.Unknown)
    }

    @Test
    fun `cerrar sesion del medico limpia el celular y borra la sesion guardada`() = runBlocking {
        val auth = FakeAuthRepository()
        var cleaned = false
        val cleaner = object : SessionCleaner {
            override val order = 0
            override suspend fun clear() { cleaned = true }
        }
        val useCase = LogoutDoctorUseCase(LogoutUseCase(auth, setOf(cleaner)))

        val result = useCase()

        assertEquals(AppResult.Success(Unit), result)
        assertTrue(cleaned)
        assertTrue(auth.loggedOut)
    }
}