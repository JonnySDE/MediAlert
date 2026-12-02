package com.cursokotlin.medialert.core.hardware.camera.presentation

import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.cursokotlin.medialert.core.hardware.camera.data.CameraXPreview
import com.cursokotlin.medialert.core.hardware.camera.domain.repositories.CameraPreview

/** Muestra lo que ve la cámara. No la abre ni la cierra: eso lo hace el Flow del escáner. */
@Composable
fun CameraPreviewView(preview: CameraPreview, modifier: Modifier = Modifier) {
    val useCase = (preview as? CameraXPreview)?.useCase ?: return
    AndroidView(
        modifier = modifier,
        factory = { context ->
            PreviewView(context).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                // TextureView: respeta el recorte y las capas de Compose
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        update = { view ->
            if (view.tag !== useCase) {
                view.tag = useCase
                useCase.surfaceProvider = view.surfaceProvider
            }
        },
    )
}
