package com.cursokotlin.medialert.features.treatment.presentation.viewmodels

import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.entities.User
import com.cursokotlin.medialert.features.auth.domain.repositories.AuthRepository
import com.cursokotlin.medialert.features.auth.domain.repositories.SessionUser
import com.cursokotlin.medialert.features.auth.domain.usecases.GetSessionUserUseCase
import com.cursokotlin.medialert.features.treatment.domain.entities.Adherence
import com.cursokotlin.medialert.features.treatment.domain.entities.Dose
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionFilter
import com.cursokotlin.medialert.features.treatment.domain.repositories.TreatmentRepository
import com.cursokotlin.medialert.features.treatment.domain.usecases.AnswerDoseUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObserveDosesUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.SyncTreatmentsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

private const val NOW = 1_795_701_600_000L // 26 nov 2026, 14:00 UTC
private const val HOUR = 3_600_000L

private class FakeTreatmentRepository : TreatmentRepository {
    val doses = MutableStateFlow<List<Dose>>(emptyList())
    var syncResult: AppResult<Unit> = AppResult.Success(Unit)
    var answered: Pair<String, DoseAction>? = null

    override fun observeDoses(fromMillis: Long, toMillis: Long): Flow<List<Dose>> = doses
    override fun observeDose(id: String): Flow<Dose?> = flowOf(doses.value.firstOrNull { it.id == id })
    override fun observeDosesForReminders(fromMillis: Long, toMillis: Long): Flow<List<Dose>> = doses
    override fun observePrescriptions(filter: PrescriptionFilter): Flow<List<Prescription>> = flowOf(emptyList())
    override fun observePrescription(id: String): Flow<Prescription?> = flowOf(null)
    override suspend fun sync(): AppResult<Unit> = syncResult
    override suspend fun startTreatment(prescriptionId: String, firstDoseAtMillis: Long) = AppResult.Success(Unit)
    override suspend fun answerDose(doseId: String, action: DoseAction): AppResult<Unit> {
        answered = doseId to action
        return AppResult.Success(Unit)
    }
    override suspend fun getAdherence(): AppResult<Adherence> = AppResult.Success(Adherence.of(0, 0, 0))
}

/** Solo responde quién inició sesión; lo demás no se usa en Hoy. */
private class FakeAuthRepository(private val user: SessionUser?) : AuthRepository {
    override suspend fun login(email: String, password: String, role: Role): AppResult<User> = error("no se usa")
    override suspend fun logout() = Unit
    override suspend fun currentUser(): SessionUser? = user
    override suspend fun register(name: String, email: String, password: String): AppResult<User> = error("no se usa")
}

private fun dose(id: String, scheduledAt: Long, status: DoseStatus) = Dose(
    id = id,
    prescriptionId = "r1",
    medication = "Amoxicilina",
    dose = "500 mg",
    instructions = "Tomar después de comer",
    scheduledAtMillis = scheduledAt,
    status = status,
    takenAtMillis = if (status == DoseStatus.TAKEN) scheduledAt + 180_000 else null,
    postponements = 0,
    maxPostponements = 3,
    postponedUntilMillis = null,
    responseDeadlineMillis = scheduledAt + 2 * HOUR,
    pendingSync = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class TodayViewModelTest {

    private val repository = FakeTreatmentRepository()

    // El reloj del ViewModel (cada minuto) no avanza solo en las pruebas
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = TodayViewModel(
        observeDoses = ObserveDosesUseCase(repository),
        syncTreatments = SyncTreatmentsUseCase(repository),
        answerDose = AnswerDoseUseCase(repository),
        timeSource = TimeSource { NOW },
        getSessionUser = GetSessionUserUseCase(
            FakeAuthRepository(SessionUser("Ana López", "ana@correo.com", Role.PATIENT)),
        ),
    )

    @Test
    fun `el saludo usa solo el primer nombre guardado en la sesion`() {
        assertEquals("Ana", viewModel().uiState.value.userName)
    }

    @Test
    fun `con tomas guardadas muestra la proxima toma y el progreso`() {
        repository.doses.value = listOf(
            dose("t1", NOW - 6 * HOUR, DoseStatus.TAKEN),
            dose("t2", NOW + 5 * 60_000, DoseStatus.PENDING),
        )

        val state = viewModel().uiState.value

        assertFalse(state.showLoading || state.showError || state.showEmpty)
        assertEquals("t2", state.nextDose?.id)
        assertEquals("en 5 min", state.nextDose?.relative)
        assertEquals(1, state.takenCount)
        assertEquals(2, state.totalCount)
    }

    @Test
    fun `sin internet y sin datos muestra error, y Reintentar lo quita`() {
        repository.syncResult = AppResult.Failure(AppError.Network)
        val viewModel = viewModel()

        assertTrue(viewModel.uiState.value.showError)
        assertEquals("SIN_CONEXION", viewModel.uiState.value.syncErrorCode)

        repository.syncResult = AppResult.Success(Unit)
        viewModel.refresh()

        assertFalse(viewModel.uiState.value.showError)
        assertTrue(viewModel.uiState.value.showEmpty)
    }

    @Test
    fun `sin internet pero con datos guardados muestra el banner y las tomas`() {
        repository.doses.value = listOf(dose("t1", NOW + HOUR, DoseStatus.PENDING))
        repository.syncResult = AppResult.Failure(AppError.Network)

        val state = viewModel().uiState.value

        assertTrue(state.showOfflineBanner)
        assertTrue(state.isOffline)
        assertNotNull(state.nextDose)
    }

    @Test
    fun `la sesion expirada se avisa para volver al login`() {
        repository.syncResult = AppResult.Failure(AppError.SessionExpired)
        assertTrue(viewModel().uiState.value.sessionExpired)
    }

    @Test
    fun `responder una toma llama al caso de uso`() {
        val viewModel = viewModel()
        viewModel.onAnswer("t2", DoseAction.TAKE)
        assertEquals("t2" to DoseAction.TAKE, repository.answered)
    }
}
