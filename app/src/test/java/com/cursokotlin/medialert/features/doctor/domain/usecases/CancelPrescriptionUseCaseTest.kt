package com.cursokotlin.medialert.features.doctor.domain.usecases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseCount
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.usescases.CancelPrescriptionUseCase

class CancelPrescriptionUseCaseTest {

    private class FakeDoctorRepository(
        private val cancelResult: AppResult<PrescriptionSummary>,
    ) : DoctorRepository {
        override suspend fun getPatients(): AppResult<List<LinkedPatient>> =
            AppResult.Success(emptyList())

        override suspend fun generateLinkCode(): AppResult<LinkCode> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun getPatientDetail(patientId: String): AppResult<PatientDetail> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun cancelPrescription(prescriptionId: String): AppResult<PrescriptionSummary> =
            cancelResult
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
    fun `cancela receta y devuelve estado cancelado`() = runBlocking {
        val cancelled = PrescriptionSummary(
            id = "rx-1",
            medication = "Amoxicilina",
            dose = "500 mg",
            intervalHours = 8,
            durationDays = 7,
            instructions = null,
            status = PrescriptionStatus.CANCELLED,
            doseCount = DoseCount(21, 5, 0, 0, 0, 16),
            adherencePercent = 100,
        )
        val useCase = CancelPrescriptionUseCase(FakeDoctorRepository(AppResult.Success(cancelled)))

        val result = useCase("rx-1")

        assertEquals(AppResult.Success(cancelled), result)
    }

    @Test
    fun `propaga error de sesion expirada al cancelar`() = runBlocking {
        val useCase = CancelPrescriptionUseCase(
            FakeDoctorRepository(AppResult.Failure(AppError.SessionExpired))
        )

        val result = useCase("rx-1")

        assertEquals(AppResult.Failure(AppError.SessionExpired), result)
    }
}