package com.cursokotlin.medialert.features.doctor.domain.usecases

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
import com.cursokotlin.medialert.features.doctor.domain.usescases.GetDoctorAlertsUseCase
import com.cursokotlin.medialert.features.doctor.domain.usescases.MarkAlertAsReadUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class DoctorAlertsUseCaseTest {

    private class FakeDoctorRepository(
        private val alertsResult: AppResult<List<DoctorAlert>> = AppResult.Success(emptyList()),
        private val markReadResult: AppResult<DoctorAlert> = AppResult.Failure(AppError.Unknown),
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
        ): AppResult<PrescriptionSummary> = AppResult.Failure(AppError.Unknown)

        override suspend fun verifyDoctorPassword(email: String, password: String): AppResult<Unit> =
            AppResult.Success(Unit)

        override suspend fun getAlerts(): AppResult<List<DoctorAlert>> = alertsResult

        override suspend fun markAlertAsRead(alertId: String): AppResult<DoctorAlert> = markReadResult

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
    fun `obtiene lista de alertas del medico`() = runBlocking {
        val alert = DoctorAlert(
            id = "al-1",
            patientId = "pat-1",
            patientName = "Ana María López",
            prescriptionId = "rx-1",
            medication = "Amoxicilina",
            dose = "500 mg",
            missedCount = 3,
            createdAt = "2026-12-01T10:00:00Z",
            readAt = null,
        )
        val useCase = GetDoctorAlertsUseCase(
            FakeDoctorRepository(
                alertsResult = AppResult.Success(
                    listOf(alert)
                )
            )
        )

        val result = useCase()

        assertEquals(AppResult.Success(listOf(alert)), result)
    }

    @Test
    fun `marca alerta como leida correctamente`() = runBlocking {
        val readAlert = DoctorAlert(
            id = "al-1",
            patientId = "pat-1",
            patientName = "Ana María López",
            prescriptionId = "rx-1",
            medication = "Amoxicilina",
            dose = "500 mg",
            missedCount = 3,
            createdAt = "2026-12-01T10:00:00Z",
            readAt = "2026-12-01T12:00:00Z",
        )
        val useCase =
            MarkAlertAsReadUseCase(FakeDoctorRepository(markReadResult = AppResult.Success(readAlert)))

        val result = useCase("al-1")

        assertEquals(AppResult.Success(readAlert), result)
    }
}