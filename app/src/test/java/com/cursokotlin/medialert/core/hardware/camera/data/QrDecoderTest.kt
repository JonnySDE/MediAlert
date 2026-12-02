package com.cursokotlin.medialert.core.hardware.camera.data

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val WIDTH = 640
private const val HEIGHT = 480

// Las cámaras suelen rellenar cada renglón con bytes extra
private const val STRIDE = 704

class QrDecoderTest {

    private val decoder = QrDecoder()

    /** Cuadro de cámara en escala de grises con el QR del médico (mismos ajustes que QrCodeGenerator) al centro. */
    private fun frameWith(content: String, rotated: Boolean = false): ByteArray {
        val size = 300
        val qr = QRCodeWriter().encode(
            content, BarcodeFormat.QR_CODE, size, size,
            mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H, EncodeHintType.MARGIN to 1),
        )
        // El último renglón no trae relleno, igual que en un celular
        val frame = ByteArray(STRIDE * (HEIGHT - 1) + WIDTH) { 200.toByte() }
        val left = (WIDTH - size) / 2
        val top = (HEIGHT - size) / 2
        for (y in 0 until size) for (x in 0 until size) {
            val dark = if (rotated) qr[y, size - 1 - x] else qr[x, y]
            frame[(top + y) * STRIDE + left + x] = (if (dark) 30 else 230).toByte()
        }
        return frame
    }

    @Test
    fun `lee el codigo que genera la app del medico`() {
        assertEquals("MED-8492", decoder.decode(frameWith("MED-8492"), STRIDE, WIDTH, HEIGHT))
    }

    @Test
    fun `lee el codigo aunque la imagen llegue girada`() {
        // El sensor de la cámara está girado 90 grados respecto a la pantalla
        assertEquals("MED-0007", decoder.decode(frameWith("MED-0007", rotated = true), STRIDE, WIDTH, HEIGHT))
    }

    @Test
    fun `sin codigo frente a la camara devuelve null y sigue funcionando`() {
        val empty = ByteArray(STRIDE * HEIGHT) { 200.toByte() }
        assertNull(decoder.decode(empty, STRIDE, WIDTH, HEIGHT))
        assertEquals("MED-8492", decoder.decode(frameWith("MED-8492"), STRIDE, WIDTH, HEIGHT))
    }
}
