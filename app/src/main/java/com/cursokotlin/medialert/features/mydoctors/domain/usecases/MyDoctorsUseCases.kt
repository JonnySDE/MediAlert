package com.cursokotlin.medialert.features.mydoctors.domain.usecases

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.mydoctors.domain.entities.LinkedDoctor
import com.cursokotlin.medialert.features.mydoctors.domain.repositories.MyDoctorsRepository
import javax.inject.Inject

class GetMyDoctorsUseCase @Inject constructor(private val repository: MyDoctorsRepository) {
    suspend operator fun invoke(): AppResult<List<LinkedDoctor>> = repository.getDoctors()
}

/** Un médico vinculado, para la pantalla Contactar médico. */
class GetMyDoctorUseCase @Inject constructor(private val repository: MyDoctorsRepository) {
    suspend operator fun invoke(id: String): AppResult<LinkedDoctor> = when (val result = repository.getDoctors()) {
        is AppResult.Failure -> result
        is AppResult.Success -> result.data.firstOrNull { it.id == id }
            ?.let { AppResult.Success(it) }
            ?: AppResult.Failure(AppError.Server("Ya no estás vinculado con este médico."))
    }
}

/** Canjea el código (escrito o leído del QR) para vincular al paciente con su médico. */
class LinkDoctorUseCase @Inject constructor(private val repository: MyDoctorsRepository) {
    suspend operator fun invoke(code: String): AppResult<LinkedDoctor> = repository.link(code)
}

/** Envía la consulta rápida. Si los datos no son válidos, no llega a la API. */
class SendConsultationUseCase @Inject constructor(private val repository: MyDoctorsRepository) {

    suspend operator fun invoke(
        doctorId: String,
        subject: String,
        message: String,
        prescriptionId: String?,
    ): AppResult<Unit> {
        val cleanSubject = subject.trim()
        val cleanMessage = message.trim()
        val errors = buildMap {
            if (cleanSubject.length !in SUBJECT_LENGTH) put(FIELD_SUBJECT, "Escribe un motivo de 3 a 120 caracteres")
            if (cleanMessage.length !in MESSAGE_LENGTH) put(FIELD_MESSAGE, "Escribe un mensaje de 10 a 1000 caracteres")
        }
        if (errors.isNotEmpty()) return AppResult.Failure(AppError.Validation(errors))
        return repository.sendConsultation(doctorId, cleanSubject, cleanMessage, prescriptionId)
    }

    companion object {
        // Mismos nombres de campo y límites que la API, así sus errores caen en el mismo lugar
        const val FIELD_SUBJECT = "motivo"
        const val FIELD_MESSAGE = "mensaje"
        val SUBJECT_LENGTH = 3..120
        val MESSAGE_LENGTH = 10..1000
    }
}
