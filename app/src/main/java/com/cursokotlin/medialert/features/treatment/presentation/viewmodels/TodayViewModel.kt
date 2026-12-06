package com.cursokotlin.medialert.features.treatment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.auth.domain.usecases.GetSessionUserUseCase
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.usecases.AnswerDoseUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObserveDosesUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.SyncTreatmentsUseCase
import com.cursokotlin.medialert.features.treatment.presentation.mappers.TodayFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val observeDoses: ObserveDosesUseCase,
    private val syncTreatments: SyncTreatmentsUseCase,
    private val answerDose: AnswerDoseUseCase,
    private val timeSource: TimeSource,
    private val getSessionUser: GetSessionUserUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    private val zone: ZoneId = ZoneId.systemDefault()

    init {
        loadUserName()
        observeToday()
        refresh()
    }

    private fun loadUserName() {
        viewModelScope.launch {
            val firstName = getSessionUser()?.name?.trim()?.substringBefore(' ').orEmpty()
            _uiState.update { it.copy(userName = firstName) }
        }
    }

    /** Lee las tomas de hoy desde Room y recalcula los textos cada minuto ("en 5 min", "Ahora"…). */
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeToday() {
        val ticks = flow {
            while (true) {
                emit(timeSource.nowMillis())
                delay(MINUTE_MS)
            }
        }.shareIn(viewModelScope, SharingStarted.Eagerly, replay = 1)

        // Si pasa la medianoche, se vuelven a pedir las tomas del nuevo día
        val doses = ticks
            .map { TodayFormatter.dayRange(it, zone) }
            .distinctUntilChanged()
            .flatMapLatest { (from, to) -> observeDoses(from, to) }

        viewModelScope.launch {
            combine(doses, ticks) { list, now -> TodayFormatter.build(list, now, zone) }
                .collect { content ->
                    _uiState.update {
                        it.copy(
                            dateLabel = content.dateLabel,
                            doses = content.doses,
                            nextDose = content.nextDose,
                            takenCount = content.takenCount,
                            totalCount = content.totalCount,
                        )
                    }
                }
        }
    }

    /** Pide a la API lo más reciente. Se llama al abrir la pantalla y con el botón Reintentar. */
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            when (val result = syncTreatments()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isSyncing = false, syncError = null, syncErrorCode = null, isOffline = false)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isSyncing = false,
                        syncError = result.error.toMessage(),
                        syncErrorCode = result.error.code(),
                        isOffline = result.error == AppError.Network,
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
        }
    }

    fun onAnswer(doseId: String, action: DoseAction) {
        viewModelScope.launch {
            val result = answerDose(doseId, action)
            if (result is AppResult.Failure) {
                _uiState.update { it.copy(message = result.error.toMessage()) }
            }
        }
    }

    fun onMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    private fun AppError.code(): String = when (this) {
        AppError.Network -> "SIN_CONEXION"
        AppError.SessionExpired -> "SESION_EXPIRADA"
        AppError.Forbidden, AppError.RoleMismatch -> "SIN_PERMISO"
        is AppError.Server, is AppError.Validation -> "ERROR_SERVIDOR"
        else -> "ERROR_DESCONOCIDO"
    }

    private companion object {
        const val MINUTE_MS = 60_000L
    }
}
