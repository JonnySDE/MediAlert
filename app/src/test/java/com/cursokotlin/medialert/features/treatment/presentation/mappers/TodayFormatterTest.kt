package com.cursokotlin.medialert.features.treatment.presentation.mappers

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId

class TodayFormatterTest {

    private val mexico = ZoneId.of("America/Mexico_City")
    private val now = 1_795_701_600_000L // 26 nov 2026, 14:00 UTC = 08:00 en Ciudad de México

    @Test
    fun `el dia local va de medianoche a medianoche en la zona del paciente`() {
        val (start, end) = TodayFormatter.dayRange(now, mexico)
        assertEquals("12:00 AM", TodayFormatter.clock(start, mexico))
        assertEquals(24 * 3_600_000L, end - start)
    }

    @Test
    fun `muestra la hora local con AM y PM`() {
        assertEquals("08:00 AM", TodayFormatter.clock(now, mexico))
        assertEquals("Jueves 26 de noviembre", TodayFormatter.dateLabel(now, mexico))
    }

    @Test
    fun `tiempo relativo en minutos y horas`() {
        assertEquals("en 5 min", TodayFormatter.relative(5 * 60_000))
        assertEquals("en 2 h 10 min", TodayFormatter.relative(130 * 60_000L))
        assertEquals("hace 3 min", TodayFormatter.relative(-3 * 60_000))
        assertEquals("ahora", TodayFormatter.relative(20_000))
    }
}
