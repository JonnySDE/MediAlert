package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.usescases.CreatePrescriptionUseCase

class GenerateLinkCodeUseCaseTest {

    private class FakeDoctorRepository(
        private val linkCodeResult: AppResult<LinkCode>,
    ) : DoctorRepository {
        override suspend fun getPatients(): AppResult<List<LinkedPatient>> =
            AppResult.Success(emptyList())

        override suspend fun generateLinkCode(): AppResult<LinkCode> = linkCodeResult

        override suspend fun getPatientDetail(patientId: String): AppResult<PatientDetail> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun cancelPrescription(prescriptionId: String): AppResult<PrescriptionSummary> =
            AppResult.Failure(AppError.Unknown)
        override suspend fun getPrescriptionDetail(prescriptionId: String): AppResult<PrescriptionDetail> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun createPrescription(
            patientId: String,
            prescription: NewPrescription,
        ): AppResult<PrescriptionSummary> = AppResult.Failure(AppError.Unknown)

        override suspend fun verifyDoctorPassword(
            email: String,
            password: String,
        ): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun getAlerts(): AppResult<List<DoctorAlert>> =
            AppResult.Success(emptyList())

        override suspend fun markAlertAsRead(alertId: String): AppResult<DoctorAlert> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun getProfile(): AppResult<DoctorProfile> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun logout(): AppResult<Unit> =
            AppResult.Success(Unit)
        override suspend fun updatePreferences(
            notifyAlerts: Boolean?,
            notifyNewPatients: Boolean?,
        ): AppResult<DoctorProfile> = AppResult.Failure(AppError.Unknown)
    }

    @Test
    fun `devuelve codigo de vinculacion generado`() = runBlocking {
        val expected = LinkCode(
            code = "MED-8492",
            expiresAt = "2026-11-30T15:00:00Z",
            validSeconds = 900,
        )
        val useCase = GenerateLinkCodeUseCase(FakeDoctorRepository(AppResult.Success(expected)))

        val result = useCase()

        assertEquals(AppResult.Success(expected), result)
    }

    @Test
    fun `propaga error de red al generar codigo`() = runBlocking {
        val useCase = GenerateLinkCodeUseCase(FakeDoctorRepository(AppResult.Failure(AppError.Network)))

        val result = useCase()

        assertEquals(AppResult.Failure(AppError.Network), result)
    }
}