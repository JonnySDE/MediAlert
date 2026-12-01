package com.cursokotlin.medialert.features.reminder.domain.usecases

import com.cursokotlin.medialert.features.reminder.domain.repositories.ReminderScheduler
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val AHORA = 1_795_701_600_000L
private const val HORA = 3_600_000L

private class FakeScheduler : ReminderScheduler {
    val programadas = mutableMapOf<String, Long>()
    val quitadas = mutableListOf<String>()
    override fun schedule(doseId: String, atMillis: Long) { programadas[doseId] = atMillis }
    override fun cancel(doseId: String) { quitadas += doseId }
}

private fun toma(id: String, programada: Long, estado: DoseStatus = DoseStatus.PENDING, pospuestaHasta: Long? = null) = Dose(
    id = id, prescriptionId = "r1", medication = "Amoxicilina", dose = "500 mg", instructions = null,
    scheduledAtMillis = programada, status = estado, takenAtMillis = null, postponements = if (pospuestaHasta != null) 1 else 0,
    maxPostponements = 3, postponedUntilMillis = pospuestaHasta, responseDeadlineMillis = programada + 2 * HORA, pendingSync = false,
)

class ReconcileRemindersUseCaseTest {

    private val scheduler = FakeScheduler()
    private val reconcile = ReconcileRemindersUseCase(scheduler)

    @Test
    fun `programa las tomas pendientes de las proximas 48 horas`() {
        val total = reconcile(listOf(toma("a", AHORA + HORA), toma("b", AHORA + 30 * HORA), toma("c", AHORA + 60 * HORA)), AHORA)
        assertEquals(2, total)
        assertEquals(mapOf("a" to AHORA + HORA, "b" to AHORA + 30 * HORA), scheduler.programadas)
        assertTrue("c" in scheduler.quitadas)
    }

    @Test
    fun `quita las alarmas de tomas respondidas o canceladas`() {
        reconcile(listOf(toma("a", AHORA + HORA, DoseStatus.TAKEN), toma("b", AHORA + 2 * HORA, DoseStatus.CANCELLED)), AHORA)
        assertTrue(scheduler.programadas.isEmpty())
        assertEquals(listOf("a", "b"), scheduler.quitadas)
    }

    @Test
    fun `una toma pospuesta suena a su nueva hora`() {
        reconcile(listOf(toma("a", AHORA - 5 * 60_000, pospuestaHasta = AHORA + 10 * 60_000)), AHORA)
        assertEquals(AHORA + 10 * 60_000, scheduler.programadas["a"])
    }
}
