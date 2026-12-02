package com.cursokotlin.medialert.core.hardware.camera.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.CameraPreview
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.QrScanEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

/** Vista previa de CameraX; la dibuja CameraPreviewView. */
internal class CameraXPreview(val useCase: Preview) : CameraPreview

/** Único lugar de la app que abre la cámara. */
@Singleton
class CameraQrDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private var camera: Camera? = null

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    fun setTorch(enabled: Boolean) {
        camera?.cameraControl?.enableTorch(enabled)
    }

    fun scan(): Flow<QrScanEvent> = callbackFlow {
        val analysisExecutor = Executors.newSingleThreadExecutor()
        val owner = ScannerLifecycleOwner()
        val preview = Preview.Builder().build()
        // Si un cuadro tarda en leerse, se descartan los atrasados y se usa el más reciente
        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        val decoder = QrDecoder()
        analysis.setAnalyzer(analysisExecutor) { image ->
            image.use { frame -> decoder.decode(frame)?.let { trySend(QrScanEvent.CodeRead(it)) } }
        }

        var provider: ProcessCameraProvider? = null
        try {
            provider = ProcessCameraProvider.awaitInstance(context)
            val bound = provider.bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            owner.start()
            camera = bound
            trySend(QrScanEvent.Ready(CameraXPreview(preview), bound.cameraInfo.hasFlashUnit()))
        } catch (e: CancellationException) {
            analysisExecutor.shutdown()
            throw e
        } catch (e: Exception) {
            Log.w("CameraQr", "No se pudo abrir la cámara", e)
            trySend(QrScanEvent.Unavailable)
        }

        // Se ejecuta al salir de la pantalla o mandar la app al fondo: libera la cámara y la linterna
        awaitClose {
            camera = null
            analysis.clearAnalyzer()
            provider?.unbind(preview, analysis)
            owner.destroy()
            analysisExecutor.shutdown()
        }
    }.flowOn(Dispatchers.Main.immediate)
}

/** Ciclo de vida propio: la cámara dura lo mismo que el Flow, no lo mismo que una Activity. */
private class ScannerLifecycleOwner : LifecycleOwner {
    private val registry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = registry

    fun start() {
        registry.currentState = Lifecycle.State.RESUMED
    }

    fun destroy() {
        // Un ciclo de vida que nunca arrancó no puede pasar a DESTROYED
        if (registry.currentState != Lifecycle.State.INITIALIZED) registry.currentState = Lifecycle.State.DESTROYED
    }
}
