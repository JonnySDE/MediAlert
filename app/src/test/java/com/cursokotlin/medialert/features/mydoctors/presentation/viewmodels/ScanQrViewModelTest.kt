package com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.HasCameraPermissionUseCase
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.ResolveCameraPermissionUseCase
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.ScanQrUseCase
import com.cursokotlin.medialert.core.hardware.camera.domain.usecases.SetScannerTorchUseCase
import com.cursokotlin.medialert.features.mydoctors.FakeMyDoctorsRepository
import com.cursokotlin.medialert.features.mydoctors.FakeQrScanner
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.LinkDoctorUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ScanQrViewModelTest {

    private val repository = FakeMyDoctorsRepository()
    private val scanner = FakeQrScanner()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = ScanQrViewModel(
        HasCameraPermissionUseCase(scanner),
        ResolveCameraPermissionUseCase(scanner),
        ScanQrUseCase(scanner),
        SetScannerTorchUseCase(scanner),
        LinkDoctorUseCase(repository),
    )

    @Test
    fun `la camara se libera al salir de la pantalla y se abre al volver`() {
        val viewModel = viewModel()
        viewModel.onVisible()
        assertTrue(scanner.isOpen)

        viewModel.onHidden()
        assertFalse(scanner.isOpen)
        assertNull(viewModel.uiState.value.preview)

        viewModel.onVisible()
        assertTrue(scanner.isOpen)
    }

    @Test
    fun `un QR valido vincula una sola vez y cierra la camara`() = runTest {
        val viewModel = viewModel()
        viewModel.onVisible()
        scanner.show("MED-8492")
        scanner.show("MED-8492")

        viewModel.linked.first()
        assertEquals(listOf("MED-8492"), repository.linkedCodes)
        assertFalse(scanner.isOpen)
    }

    @Test
    fun `un QR de otra app solo avisa y sigue escaneando`() {
        val viewModel = viewModel()
        viewModel.onVisible()
        scanner.show("https://ejemplo.com")

        assertNotNull(viewModel.uiState.value.hint)
        assertTrue(repository.linkedCodes.isEmpty())
        assertTrue(scanner.isOpen)
    }

    @Test
    fun `si el codigo vencio, la camara espera a que se toque volver a escanear`() {
        repository.linkResult = AppResult.Failure(AppError.Server("El código no es válido o ya expiró"))
        val viewModel = viewModel()
        viewModel.onVisible()
        scanner.show("MED-0000")

        assertEquals("El código no es válido o ya expiró", viewModel.uiState.value.errorMessage)
        // Salir y volver a la app no gasta otro intento
        viewModel.onHidden()
        viewModel.onVisible()
        assertFalse(scanner.isOpen)

        viewModel.onRetry()
        assertTrue(scanner.isOpen)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `sin permiso lo pide, y al segundo rechazo manda a Ajustes`() {
        scanner.permission = false
        val viewModel = viewModel()
        viewModel.onVisible()
        assertEquals(ScanStep.ASK_PERMISSION, viewModel.uiState.value.step)

        viewModel.onPermissionDialogShown()
        viewModel.onPermissionResult(granted = false, rationaleBefore = false, rationaleAfter = true)
        assertEquals(ScanStep.DENIED, viewModel.uiState.value.step)

        viewModel.onPermissionResult(granted = false, rationaleBefore = true, rationaleAfter = false)
        assertEquals(ScanStep.DENIED_PERMANENTLY, viewModel.uiState.value.step)
        assertEquals(0, scanner.timesOpened)

        // El usuario lo activa en Ajustes y regresa
        viewModel.onHidden()
        scanner.permission = true
        viewModel.onVisible()
        assertEquals(ScanStep.SCANNING, viewModel.uiState.value.step)
        assertTrue(scanner.isOpen)
    }

    @Test
    fun `cerrar el dialogo sin responder no cuenta como rechazo permanente`() {
        scanner.permission = false
        val viewModel = viewModel()
        viewModel.onVisible()
        repeat(2) { viewModel.onPermissionResult(granted = false, rationaleBefore = false, rationaleAfter = false) }
        assertEquals(ScanStep.DENIED, viewModel.uiState.value.step)
    }
}
