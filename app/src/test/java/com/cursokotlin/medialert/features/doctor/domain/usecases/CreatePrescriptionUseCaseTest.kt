package com.cursokotlin.medialert.features.doctor.domain.usecases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseCount
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.entities.SignatureMethod
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.usescases.CreatePrescriptionUseCase

class CreatePrescriptionUseCaseTest {

    private class FakeDoctorRepository(
        private val createResult: AppResult<PrescriptionSummary>,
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
            AppResult.Failure(AppError.Unknown)

        override suspend fun createPrescription(
            patientId: String,
            prescription: NewPrescription,
        ): AppResult<PrescriptionSummary> = createResult

        override suspend fun verifyDoctorPassword(email: String, password: String): AppResult<Unit> =
            AppResult.Success(Unit)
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
    fun `emite receta firmada con huella`() = runBlocking {
        val request = NewPrescription(
            medication = "Ibuprofeno",
            dose = "400 mg",
            intervalHours = 8,
            durationDays = 5,
            instructions = "Tomar después de los alimentos",
            signatureMethod = SignatureMethod.FINGERPRINT,
        )
        val created = PrescriptionSummary(
            id = "rx-new",
            medication = "Ibuprofeno",
            dose = "400 mg",
            intervalHours = 8,
            durationDays = 5,
            instructions = "Tomar después de los alimentos",
            status = PrescriptionStatus.PENDING_START,
            doseCount = DoseCount(15, 0, 0, 0, 15, 0),
            adherencePercent = null,
        )
        val useCase = CreatePrescriptionUseCase(FakeDoctorRepository(AppResult.Success(created)))

        val result = useCase("patient-1", request)

        assertEquals(AppResult.Success(created), result)
    }
}