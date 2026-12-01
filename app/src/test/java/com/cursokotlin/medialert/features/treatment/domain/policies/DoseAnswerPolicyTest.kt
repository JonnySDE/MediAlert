package com.cursokotlin.medialert.features.treatment.domain.policies

import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MIN = 60_000L
private const val HORA = 60 * MIN
private const val PROGRAMADA = 1_795_701_600_000L

private fun toma(estado: DoseStatus = DoseStatus.PENDING, pospuesta: Int = 0) = Dose(
    id = "t1", prescriptionId = "r1", medication = "Amoxicilina", dose = "500 mg", instructions = null,
    scheduledAtMillis = PROGRAMADA, status = estado, takenAtMillis = null, postponements = pospuesta,
    maxPostponements = 3, postponedUntilMillis = null, responseDeadlineMillis = PROGRAMADA + 2 * HORA, pendingSync = false,
)

class DoseAnswerPolicyTest {

    @Test
    fun `se puede responder dentro de la tolerancia`() {
        assertNull(DoseAnswerPolicy.rejectionReason(toma(), DoseAction.TAKE, PROGRAMADA + 10 * MIN))
        assertNull(DoseAnswerPolicy.rejectionReason(toma(), DoseAction.TAKE, PROGRAMADA - HORA))
    }

    @Test
    fun `no se puede responder fuera de tiempo ni dos veces`() {
        assertNotNull(DoseAnswerPolicy.rejectionReason(toma(), DoseAction.TAKE, PROGRAMADA + 3 * HORA))
        assertNotNull(DoseAnswerPolicy.rejectionReason(toma(), DoseAction.TAKE, PROGRAMADA - 3 * HORA))
        assertNotNull(DoseAnswerPolicy.rejectionReason(toma(DoseStatus.TAKEN), DoseAction.SKIP, PROGRAMADA))
    }

    @Test
    fun `solo se pospone tres veces`() {
        assertNull(DoseAnswerPolicy.rejectionReason(toma(pospuesta = 2), DoseAction.POSTPONE, PROGRAMADA))
        assertEquals("Ya pospusiste esta toma 3 veces.", DoseAnswerPolicy.rejectionReason(toma(pospuesta = 3), DoseAction.POSTPONE, PROGRAMADA))
    }

    @Test
    fun `tomar guarda la hora y queda pendiente de enviar`() {
        val ahora = PROGRAMADA + 3 * MIN
        val resultado = DoseAnswerPolicy.apply(toma(), DoseAction.TAKE, ahora)
        assertEquals(DoseStatus.TAKEN, resultado.status)
        assertEquals(ahora, resultado.takenAtMillis)
        assertTrue(resultado.pendingSync)
    }

    @Test
    fun `posponer suma una vez y avisa en 15 minutos`() {
        val resultado = DoseAnswerPolicy.apply(toma(pospuesta = 1), DoseAction.POSTPONE, PROGRAMADA)
        assertEquals(DoseStatus.PENDING, resultado.status)
        assertEquals(2, resultado.postponements)
        assertEquals(PROGRAMADA + 15 * MIN, resultado.postponedUntilMillis)
    }
}
