package com.cursokotlin.medialert.features.mydoctors

import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.CameraPreview
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScanEvent
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScannerRepository
import com.cursokotlin.medialert.features.mydoctors.domain.entities.LinkedDoctor
import com.cursokotlin.medialert.features.mydoctors.domain.repositories.MyDoctorsRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

val doctor = LinkedDoctor("m1", "Dr. Carlos Méndez", "dr.mendez@medialert.test", "+529611234567", 0L, emptyList())

class FakeMyDoctorsRepository : MyDoctorsRepository {
    var linkResult: AppResult<LinkedDoctor> = AppResult.Success(doctor)
    val linkedCodes = mutableListOf<String>()
    val consultations = mutableListOf<List<String?>>()

    override suspend fun getDoctors(): AppResult<List<LinkedDoctor>> = AppResult.Success(listOf(doctor))

    override suspend fun link(code: String): AppResult<LinkedDoctor> {
        linkedCodes += code
        return linkResult
    }

    override suspend fun sendConsultation(doctorId: String, subject: String, message: String, prescriptionId: String?): AppResult<Unit> {
        consultations += listOf(doctorId, subject, message, prescriptionId)
        return AppResult.Success(Unit)
    }
}

/** Cámara falsa: registra si está abierta y entrega los códigos que se le pidan. */
class FakeQrScanner(var permission: Boolean = true) : QrScannerRepository {
    private val reads = Channel<String>(Channel.UNLIMITED)
    private var deniedOnce = false
    var isOpen = false
    var timesOpened = 0

    fun show(text: String) {
        reads.trySend(text)
    }

    override fun hasPermission() = permission

    override fun scan(): Flow<QrScanEvent> = flow {
        isOpen = true
        timesOpened++
        try {
            emit(QrScanEvent.Ready(object : CameraPreview {}, hasTorch = true))
            for (text in reads) emit(QrScanEvent.CodeRead(text))
        } finally {
            isOpen = false
        }
    }

    override fun setTorch(enabled: Boolean) = Unit
    override suspend fun wasPermissionDenied() = deniedOnce
    override suspend fun markPermissionDenied() {
        deniedOnce = true
    }
}
