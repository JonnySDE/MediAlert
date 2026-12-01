package com.cursokotlin.medialert.features.treatment.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.treatment.domain.entities.Prescription
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.treatment.domain.policies.TreatmentSchedule
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObservePrescriptionUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.StartTreatmentUseCase
import com.cursokotlin.medialert.features.treatment.presentation.mappers.TodayFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

enum class StartMode { NOW, CUSTOM }

data class StartTreatmentUiState(
    val loading: Boolean = true,
    val title: String = "",
    /** "Cada 8 horas · Durante 5 días" */
    val schedule: String = "",
    val instructions: String? = null,
    val totalDoses: Int = 0,
    val alreadyStarted: Boolean = false,
    val mode: StartMode = StartMode.NOW,
    val customHour: Int = 8,
    val customMinute: Int = 0,
    /** "08:00 AM" de la hora elegida */
    val customLabel: String = "08:00 AM",
    /** Horas del primer día: "08:00 AM", "04:00 PM", "12:00 AM" */
    val firstDay: List<String> = emptyList(),
    /** "Termina el martes 24 de noviembre a las 12:00 AM" */
    val endLabel: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false,
)

sealed interface StartTreatmentEvent {
    data object Started : StartTreatmentEvent
}

@HiltViewModel
class StartTreatmentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observePrescription: ObservePrescriptionUseCase,
    private val startTreatment: StartTreatmentUseCase,
    private val timeSource: TimeSource,
) : ViewModel() {

    // La ruta de navegación guarda el id con el nombre de su propiedad
    private val prescriptionId: String = checkNotNull(savedStateHandle["prescriptionId"])
    private val zone = ZoneId.systemDefault()
    private val longDate = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "MX"))
    private var prescription: Prescription? = null

    private val _uiState = MutableStateFlow(StartTreatmentUiState())
    val uiState: StateFlow<StartTreatmentUiState> = _uiState.asStateFlow()

    private val _events = Channel<StartTreatmentEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            observePrescription(prescriptionId).collect { p ->
                prescription = p
                if (p != null) {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            title = "${p.medication} · ${p.dose}",
                            schedule = "Cada ${p.intervalHours} horas · Durante ${p.durationDays} ${if (p.durationDays == 1) "día" else "días"}",
                            instructions = p.instructions,
                            totalDoses = p.totalDoses,
                            alreadyStarted = p.status != PrescriptionStatus.PENDING_START,
                        )
                    }
                    recalculate()
                }
            }
        }
    }

    fun onModeChange(mode: StartMode) {
        _uiState.update { it.copy(mode = mode, errorMessage = null) }
        recalculate()
    }

    fun onCustomTime(hour: Int, minute: Int) {
        _uiState.update { it.copy(mode = StartMode.CUSTOM, customHour = hour, customMinute = minute, errorMessage = null) }
        recalculate()
    }

    fun onConfirm() {
        val current = _uiState.value
        if (current.isSubmitting || current.alreadyStarted || prescription == null) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = startTreatment(prescriptionId, firstDoseMillis())) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _events.send(StartTreatmentEvent.Started)
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = if (result.error == AppError.Network) {
                            "Se necesita internet para activar el tratamiento."
                        } else {
                            result.error.toMessage()
                        },
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
        }
    }

    /** Ahora mismo, o la siguiente vez que llegue la hora elegida (hoy o mañana). */
    private fun firstDoseMillis(): Long {
        val now = timeSource.nowMillis()
        val state = _uiState.value
        if (state.mode == StartMode.NOW) return now
        val today = Instant.ofEpochMilli(now).atZone(zone)
        var chosen = today.with(LocalTime.of(state.customHour, state.customMinute)).withSecond(0).withNano(0)
        if (!chosen.toInstant().isAfter(Instant.ofEpochMilli(now))) chosen = chosen.plusDays(1)
        return chosen.toInstant().toEpochMilli()
    }

    private fun recalculate() {
        val p = prescription ?: return
        val first = firstDoseMillis()
        val total = p.totalDoses
        val last = TreatmentSchedule.lastDose(first, p.intervalHours, total)
        val endDate = Instant.ofEpochMilli(last).atZone(zone).format(longDate)
        _uiState.update {
            it.copy(
                customLabel = TodayFormatter.clock(
                    Instant.ofEpochMilli(timeSource.nowMillis()).atZone(zone).with(LocalTime.of(it.customHour, it.customMinute)).toInstant().toEpochMilli(),
                    zone,
                ),
                firstDay = TreatmentSchedule.firstDay(first, p.intervalHours, total).map { t -> TodayFormatter.clock(t, zone) },
                endLabel = "Termina el $endDate a las ${TodayFormatter.clock(last, zone)}",
            )
        }
    }
}
