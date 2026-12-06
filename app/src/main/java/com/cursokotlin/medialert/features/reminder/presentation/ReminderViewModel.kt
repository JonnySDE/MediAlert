package com.cursokotlin.medialert.features.reminder.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.permissions.domain.usecases.GetPermissionsStatusUseCase
import com.cursokotlin.medialert.features.permissions.domain.usecases.SetFlashlightAlertUseCase
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.usecases.AnswerDoseUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObserveDoseUseCase
import com.cursokotlin.medialert.features.treatment.presentation.mappers.TodayFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

data class ReminderUiState(
    val loading: Boolean = true,
    /** "02:00 PM" */
    val time: String = "",
    val title: String = "",
    val detail: String = "",
    /** El interruptor de la linterna solo aparece si el celular tiene flash. */
    val flashlightAvailable: Boolean = false,
    val flashlightOn: Boolean = false,
    /** "Pospuesta 1 de 3 veces"; null si no se ha pospuesto */
    val postponedLabel: String? = null,
    val canPostpone: Boolean = true,
    /** "Si no respondes, se marcará como perdida a las 04:00 PM" */
    val deadlineLabel: String = "",
    val isAnswering: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class ReminderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeDose: ObserveDoseUseCase,
    private val answerDose: AnswerDoseUseCase,
    private val getPermissionsStatus: GetPermissionsStatusUseCase,
    private val setFlashlightAlert: SetFlashlightAlertUseCase,
) : ViewModel() {

    // La actividad recibe el id de la toma en su Intent
    private val doseId: String = checkNotNull(savedStateHandle[ReminderActivity.EXTRA_DOSE_ID])
    private val zone = ZoneId.systemDefault()

    private val _uiState = MutableStateFlow(ReminderUiState())
    val uiState: StateFlow<ReminderUiState> = _uiState.asStateFlow()

    /** Se emite cuando la toma ya no está pendiente: la pantalla se cierra. */
    private val _closed = Channel<Unit>(Channel.CONFLATED)
    val closed = _closed.receiveAsFlow()

    init {
        viewModelScope.launch {
            val status = getPermissionsStatus()
            _uiState.update { it.copy(flashlightAvailable = status.flashlightAvailable, flashlightOn = status.flashlightEnabled) }
        }
        viewModelScope.launch {
            observeDose(doseId).collect { dose ->
                if (dose == null || dose.status != DoseStatus.PENDING) {
                    _closed.send(Unit)
                    return@collect
                }
                _uiState.update {
                    it.copy(
                        loading = false,
                        time = TodayFormatter.clock(dose.scheduledAtMillis, zone),
                        title = "${dose.medication} · ${dose.dose}",
                        // El título ya lleva la dosis; aquí solo van las indicaciones del médico
                        detail = dose.instructions.orEmpty(),
                        postponedLabel = if (dose.postponements > 0) {
                            "Pospuesta ${dose.postponements} de ${dose.maxPostponements} veces"
                        } else {
                            null
                        },
                        canPostpone = dose.postponements < dose.maxPostponements,
                        deadlineLabel = "Si no respondes, se marcará como perdida a las ${TodayFormatter.clock(dose.responseDeadlineMillis, zone)}",
                    )
                }
            }
        }
    }

    /** Es la misma opción de Mi perfil; si se apaga, la linterna deja de parpadear en ese momento. */
    fun onFlashlightToggle(enabled: Boolean) {
        _uiState.update { it.copy(flashlightOn = enabled) }
        viewModelScope.launch { setFlashlightAlert(enabled) }
    }

    fun onAnswer(action: DoseAction) {
        if (_uiState.value.isAnswering) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAnswering = true, errorMessage = null) }
            when (val result = answerDose(doseId, action)) {
                // Posponer deja la toma pendiente, así que la pantalla se cierra aquí
                is AppResult.Success -> if (action == DoseAction.POSTPONE) _closed.send(Unit)
                is AppResult.Failure -> _uiState.update { it.copy(isAnswering = false, errorMessage = result.error.toMessage()) }
            }
        }
    }
}
