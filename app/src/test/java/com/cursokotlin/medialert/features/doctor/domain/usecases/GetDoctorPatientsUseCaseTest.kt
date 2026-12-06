package com.cursokotlin.medialert.features.doctor.domain.usescases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.domain.repositories.DoctorRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkCode
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.NewPrescription
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorProfile
import com.cursokotlin.medialert.features.doctor.domain.usescases.CreatePrescriptionUseCase


class GetDoctorPatientsUseCaseTest {

    private class FakeDoctorRepository(
        private val result: AppResult<List<LinkedPatient>>,
    ) : DoctorRepository {
        override suspend fun getPatients(): AppResult<List<LinkedPatient>> = result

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
    fun `ordena pacientes por prioridad de atencion`() = runBlocking {
        val okPatient = samplePatient(id = "1", name = "Ana", adherence = 96, missed = 0, postponed = 0)
        val warningPatient = samplePatient(id = "2", name = "Aurora", adherence = 78, missed = 0, postponed = 1)
        val criticalPatient = samplePatient(id = "3", name = "Roberto", adherence = 45, missed = 3, postponed = 0)

        val useCase = GetDoctorPatientsUseCase(
            FakeDoctorRepository(AppResult.Success(listOf(okPatient, warningPatient, criticalPatient)))
        )

        val result = useCase()

        assertTrue(result is AppResult.Success<*>)
        val orderedIds = (result as AppResult.Success<List<LinkedPatient>>).data.map { it.id }
        assertEquals(listOf("3", "2", "1"), orderedIds)
    }

    @Test
    fun `propaga error del repositorio`() = runBlocking {
        val useCase = GetDoctorPatientsUseCase(
            FakeDoctorRepository(AppResult.Failure(AppError.SessionExpired))
        )

        val result = useCase()

        assertEquals(AppResult.Failure(AppError.SessionExpired), result)
    }

    private fun samplePatient(
        id: String,
        name: String,
        adherence: Int?,
        missed: Int,
        postponed: Int,
    ) = LinkedPatient(
        id = id,
        name = name,
        email = "$name@test.com",
        linkedAt = "2026-11-30T10:00:00Z",
        activePrescriptions = 1,
        mainMedication = "Losartán 50 mg",
        adherencePercent = adherence,
        consecutiveMissedDoses = missed,
        postponedDoses = postponed,
        unreadAlerts = if (missed > 0) 1 else 0,
        unreadConsultations = 0,
    )

}