package com.cursokotlin.medialert.features.mydoctors.domain

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.mydoctors.FakeMyDoctorsRepository
import com.cursokotlin.medialert.features.mydoctors.domain.policies.LinkCode
import com.cursokotlin.medialert.features.mydoctors.domain.policies.PhoneNumber
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.GetMyDoctorUseCase
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.SendConsultationUseCase
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.initials
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MyDoctorsDomainTest {

    private val repository = FakeMyDoctorsRepository()

    @Test
    fun `acepta el codigo escrito de varias formas`() {
        listOf("8492", "MED-8492", "med-8492", " MED 8492 ").forEach { assertEquals("MED-8492", LinkCode.fromTyped(it)) }
        listOf("", "849", "84921", "ABC-8492").forEach { assertNull(LinkCode.fromTyped(it)) }
    }

    @Test
    fun `solo acepta codigos QR de MediAlert`() {
        assertEquals("MED-8492", LinkCode.fromQr("MED-8492"))
        listOf("8492", "https://ejemplo.com/MED-8492", "MED-84921").forEach { assertNull(LinkCode.fromQr(it)) }
    }

    @Test
    fun `WhatsApp recibe el numero con lada de pais`() {
        assertEquals("529611234567", PhoneNumber.forWhatsApp("961 123 4567"))
        assertEquals("529611234567", PhoneNumber.forWhatsApp("+52 (961) 123-4567"))
    }

    @Test
    fun `las iniciales no cuentan el titulo`() {
        assertEquals("CM", initials("Dr. Carlos Méndez"))
        assertEquals("A", initials("Ana"))
    }

    @Test
    fun `una consulta incompleta marca los campos y no llega a la API`() = runTest {
        val result = SendConsultationUseCase(repository)("m1", " a ", "corto", null)
        val fields = ((result as AppResult.Failure).error as AppError.Validation).fields
        assertEquals(setOf("motivo", "mensaje"), fields.keys)
        assertTrue(repository.consultations.isEmpty())
    }

    @Test
    fun `una consulta valida se envia sin espacios sobrantes`() = runTest {
        val result = SendConsultationUseCase(repository)("m1", " Duda ", " ¿La tomo antes de cenar? ", "r1")
        assertTrue(result is AppResult.Success)
        assertEquals(listOf(listOf("m1", "Duda", "¿La tomo antes de cenar?", "r1")), repository.consultations)
    }

    @Test
    fun `contactar a un medico ya desvinculado da un error claro`() = runTest {
        assertTrue(GetMyDoctorUseCase(repository)("m1") is AppResult.Success)
        assertTrue((GetMyDoctorUseCase(repository)("otro") as AppResult.Failure).error is AppError.Server)
    }
}
