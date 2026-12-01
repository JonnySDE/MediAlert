package com.cursokotlin.medialert.features.treatment.domain.policies

import org.junit.Assert.assertEquals
import org.junit.Test

class TreatmentScheduleTest {

    private val hora = 3_600_000L
    private val primera = 1_795_701_600_000L

    @Test
    fun `cinco dias cada ocho horas son quince tomas`() {
        assertEquals(15, TreatmentSchedule.totalDoses(durationDays = 5, intervalHours = 8))
    }

    @Test
    fun `el primer dia tiene tres tomas cada ocho horas`() {
        assertEquals(
            listOf(primera, primera + 8 * hora, primera + 16 * hora),
            TreatmentSchedule.firstDay(primera, intervalHours = 8, totalDoses = 15),
        )
    }

    @Test
    fun `la ultima toma es la primera mas catorce intervalos`() {
        assertEquals(primera + 14 * 8 * hora, TreatmentSchedule.lastDose(primera, intervalHours = 8, totalDoses = 15))
    }
}
