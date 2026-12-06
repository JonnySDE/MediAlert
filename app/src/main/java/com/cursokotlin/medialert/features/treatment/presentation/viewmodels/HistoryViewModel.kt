package com.cursokotlin.medialert.features.treatment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionFilter
import com.cursokotlin.medialert.features.treatment.domain.usecases.GetAdherenceUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObserveDosesUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObservePrescriptionsUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.SyncTreatmentsUseCase
import com.cursokotlin.medialert.features.treatment.presentation.mappers.AdherenceUi
import com.cursokotlin.medialert.features.treatment.presentation.mappers.DoseDayUi
import com.cursokotlin.medialert.features.treatment.presentation.mappers.HistoryFormatter
import com.cursokotlin.medialert.features.treatment.presentation.mappers.PastTreatmentUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

enum class HistoryTab { TREATMENTS, DOSES }

data class HistoryUiState(
    val tab: HistoryTab = HistoryTab.TREATMENTS,
    val adherence: AdherenceUi? = null,
    val treatments: List<PastTreatmentUi> = emptyList(),
    val doseDays: List<DoseDayUi> = emptyList(),
    val isSyncing: Boolean = true,
    val syncError: String? = null,
    val sessionExpired: Boolean = false,
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val observePrescriptions: ObservePrescriptionsUseCase,
    private val observeDoses: ObserveDosesUseCase,
    private val getAdherence: GetAdherenceUseCase,
    private val syncTreatments: SyncTreatmentsUseCase,
    private val timeSource: TimeSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val zone = ZoneId.systemDefault()

    init {
        viewModelScope.launch {
            observePrescriptions(PrescriptionFilter.HISTORY).collect { list ->
                _uiState.update { state -> state.copy(treatments = list.map { HistoryFormatter.treatment(it, zone) }) }
            }
        }
        viewModelScope.launch {
            val now = timeSource.nowMillis()
            // Registro de los últimos días; las tomas futuras no aparecen porque siguen pendientes
            observeDoses(now - LOG_DAYS * DAY_MS, now + DAY_MS).collect { doses ->
                _uiState.update { it.copy(doseDays = HistoryFormatter.doseLog(doses, now, zone)) }
                loadAdherence()
            }
        }
        refresh()
    }

    fun onTabChange(tab: HistoryTab) {
        _uiState.update { it.copy(tab = tab) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            when (val result = syncTreatments()) {
                is AppResult.Success -> _uiState.update { it.copy(isSyncing = false, syncError = null) }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isSyncing = false,
                        syncError = result.error.toMessage(),
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
            loadAdherence()
        }
    }

    private suspend fun loadAdherence() {
        val result = getAdherence()
        if (result is AppResult.Success) {
            _uiState.update { it.copy(adherence = HistoryFormatter.adherence(result.data)) }
        }
    }

    private companion object {
        const val DAY_MS = 24 * 3_600_000L
        const val LOG_DAYS = 14
    }
}
