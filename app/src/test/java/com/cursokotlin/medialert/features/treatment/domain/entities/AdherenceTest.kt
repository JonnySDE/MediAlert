package com.cursokotlin.medialert.features.treatment.domain.entities

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdherenceTest {

    @Test
    fun `sin tomas resueltas el cumplimiento es null`() {
        assertNull(Adherence.of(taken = 0, skipped = 0, missed = 0).percentage)
    }

    @Test
    fun `cuenta tomadas entre tomadas, omitidas y perdidas`() {
        val adherence = Adherence.of(taken = 48, skipped = 2, missed = 2)
        assertEquals(92, adherence.percentage)
        assertEquals(52, adherence.resolved)
    }

    @Test
    fun `los empates redondean al par igual que la API`() {
        // 1 de 8 = 12.5 % → 12, como round() de Python
        assertEquals(12, Adherence.of(taken = 1, skipped = 7, missed = 0).percentage)
        // 3 de 8 = 37.5 % → 38
        assertEquals(38, Adherence.of(taken = 3, skipped = 5, missed = 0).percentage)
    }
}
