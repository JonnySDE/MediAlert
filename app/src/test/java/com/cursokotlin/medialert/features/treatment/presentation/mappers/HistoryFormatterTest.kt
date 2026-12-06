package com.cursokotlin.medialert.features.treatment.presentation.mappers

import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset

private const val NOW = 1_795_701_600_000L // 26 nov 2026, 14:00 UTC
private const val HOUR = 3_600_000L

private fun dose(id: String, at: Long, status: DoseStatus) = Dose(
    id = id,
    prescriptionId = "r1",
    medication = "Amoxicilina",
    dose = "500 mg",
    instructions = null,
    scheduledAtMillis = at,
    status = status,
    takenAtMillis = if (status == DoseStatus.TAKEN) at + 180_000 else null,
    postponements = 0,
    maxPostponements = 3,
    postponedUntilMillis = null,
    responseDeadlineMillis = at + 2 * HOUR,
    pendingSync = false,
)

class HistoryFormatterTest {

    private val zone = ZoneOffset.UTC

    @Test
    fun `el registro agrupa por dia y deja fuera las tomas pendientes`() {
        val days = HistoryFormatter.doseLog(
            listOf(
                dose("a", NOW - 6 * HOUR, DoseStatus.TAKEN),
                dose("b", NOW + 2 * HOUR, DoseStatus.PENDING),
                dose("c", NOW - 20 * HOUR, DoseStatus.MISSED),
            ),
            NOW,
            zone,
        )
        assertEquals(listOf("HOY · 26 NOV", "AYER · 25 NOV"), days.map { it.label })
        assertEquals("Tomada a las 08:03 AM", days[0].doses.single().detail)
        assertEquals(DoseStatus.MISSED, days[1].doses.single().status)
    }

    @Test
    fun `sin tomas resueltas el cumplimiento se muestra con guion`() {
        val ui = HistoryFormatter.adherence(Adherence.of(0, 0, 0))
        assertEquals("—", ui.percentageLabel)
        assertEquals("0 de 0 tomas resueltas", ui.summary)
    }
}
