package com.cursokotlin.medialert.features.treatment.data.datasources.remote.mapper

import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.DoseCountDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.DoseDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.PersonDto
import com.cursokotlin.medialert.features.treatment.data.datasources.remote.models.PrescriptionDto
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteMapperTest {

    @Test
    fun `lee las fechas de la API con y sin microsegundos`() {
        assertEquals(1_795_701_600_000, "2026-11-26T14:00:00Z".isoToMillis())
        assertEquals(1_795_701_600_123, "2026-11-26T14:00:00.123456Z".isoToMillis())
        assertEquals(1_795_701_600_000, "2026-11-26T14:00:00+00:00".isoToMillis())
    }

    @Test
    fun `traduce los estados de la API a los de la app`() {
        assertEquals(PrescriptionStatus.PENDING_START, "POR_INICIAR".toPrescriptionStatus())
        assertEquals(PrescriptionStatus.IN_PROGRESS, "EN_CURSO".toPrescriptionStatus())
        assertEquals(DoseStatus.SKIPPED, "OMITIDA".toDoseStatus())
        assertEquals(DoseStatus.MISSED, "PERDIDA".toDoseStatus())
    }

    @Test
    fun `convierte una receta por iniciar en entidad de Room`() {
        val entity = PrescriptionDto(
            id = "r1",
            medicamento = "Ibuprofeno",
            dosis = "400 mg (1 tableta)",
            intervaloHoras = 8,
            duracionDias = 5,
            indicaciones = "Tomar después de los alimentos con agua.",
            estado = "POR_INICIAR",
            medico = PersonDto(id = "m1", nombre = "Dr. Carlos Méndez"),
            conteo = DoseCountDto(total = 15),
            creadaEn = "2026-11-26T14:00:00Z",
            actualizadaEn = "2026-11-26T14:00:00Z",
        ).toEntity()

        assertEquals("PENDING_START", entity.status)
        assertEquals("Dr. Carlos Méndez", entity.doctorName)
        assertEquals(15, entity.totalDoses)
        assertNull(entity.startedAtMillis)
    }

    @Test
    fun `una toma de la API nunca queda como pendiente de enviar`() {
        val entity = DoseDto(
            id = "t1",
            recetaId = "r1",
            medicamento = "Ibuprofeno",
            dosis = "400 mg",
            programadaEn = "2026-11-26T14:00:00Z",
            estado = "TOMADA",
            tomadaEn = "2026-11-26T14:03:00Z",
            posposiciones = 1,
            maxPosposiciones = 3,
            limiteRespuesta = "2026-11-26T16:00:00Z",
            actualizadaEn = "2026-11-26T14:03:00Z",
        ).toEntity()

        assertEquals("TAKEN", entity.status)
        assertEquals(1_795_701_780_000, entity.takenAtMillis)
        assertEquals(1_795_708_800_000, entity.responseDeadlineMillis)
        assertFalse(entity.pendingSync)
    }
}
