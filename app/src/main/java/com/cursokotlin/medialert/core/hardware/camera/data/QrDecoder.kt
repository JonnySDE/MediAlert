package com.cursokotlin.medialert.core.hardware.camera.data

import androidx.camera.core.ImageProxy
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer

/** Busca un código QR en una imagen en escala de grises, con la misma librería que genera el del médico. */
internal class QrDecoder {

    private val reader = MultiFormatReader().apply {
        setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE)))
    }

    fun decode(image: ImageProxy): String? {
        // El primer plano del formato YUV es la luminosidad, que es todo lo que necesita un QR
        val plane = image.planes[0]
        val buffer = plane.buffer.apply { rewind() }
        val bytes = ByteArray(buffer.remaining()).also { buffer.get(it) }
        return decode(bytes, plane.rowStride, image.width, image.height)
    }

    fun decode(luminance: ByteArray, rowStride: Int, width: Int, height: Int): String? {
        val source = PlanarYUVLuminanceSource(luminance, rowStride, height, 0, 0, width, height, false)
        return try {
            reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
        } catch (_: ReaderException) {
            null // En este cuadro no hay ningún QR legible
        } finally {
            reader.reset()
        }
    }
}
