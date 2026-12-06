package com.cursokotlin.medialert.features.doctor.domain.usecases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseCount
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetPrescriptionDetailUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.usescases.CreatePrescriptionUseCase

class GetPrescriptionDetailUseCaseTest {

    private class FakeDoctorRepository(
        private val detailResult: AppResult<PrescriptionDetail>,
    ) : DoctorRepository {
        override suspend fun getPatients(): AppResult<List<LinkedPatient>> =
            AppResult.Success(emptyList())

        override suspend fun generateLinkCode(): AppResult<LinkCode> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun getPatientDetail(patientId: String): AppResult<PatientDetail> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun cancelPrescription(prescriptionId: String): AppResult<PrescriptionSummary> =
            AppResult.Failure(AppError.Unknown)

        override suspend fun getPrescriptionDetail(prescriptionId: String): AppResult<PrescriptionDetail> =
            detailResult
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
    fun `obtiene detalle completo de la receta`() = runBlocking {
        val expected = PrescriptionDetail(
            id = "rx-1",
            medication = "Amoxicilina",
            dose = "500 mg",
            intervalHours = 8,
            durationDays = 7,
            instructions = "Tomar después de los alimentos",
            status = PrescriptionStatus.ACTIVE,
            patientName = "Ana María López",
            doseCount = DoseCount(total = 21, taken = 18, skipped = 1, missed = 2, pending = 0, cancelled = 0),
            adherencePercent = 86,
            endsAt = "2026-11-24T12:00:00Z",
            doses = emptyList(),
        )
        val useCase =
            GetPrescriptionDetailUseCase(FakeDoctorRepository(AppResult.Success(expected)))

        val result = useCase("rx-1")

        assertEquals(AppResult.Success(expected), result)
    }

    @Test
    fun `propaga error de red al consultar receta`() = runBlocking {
        val useCase = GetPrescriptionDetailUseCase(
            FakeDoctorRepository(AppResult.Failure(AppError.Network))
        )

        val result = useCase("rx-1")

        assertEquals(AppResult.Failure(AppError.Network), result)
    }
}