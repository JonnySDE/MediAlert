package com.cursokotlin.medialert.features.permissions.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.permissions.domain.entities.NotificationAction
import com.cursokotlin.medialert.features.permissions.domain.usecases.GetPermissionsStatusUseCase
import com.cursokotlin.medialert.features.permissions.domain.usecases.ResolveNotificationActionUseCase
import com.cursokotlin.medialert.features.permissions.domain.usecases.SetFlashlightAlertUseCase
import com.cursokotlin.medialert.features.permissions.domain.usecases.TestFlashlightUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PermissionsViewModel @Inject constructor(
    private val getPermissionsStatus: GetPermissionsStatusUseCase,
    private val resolveNotificationAction: ResolveNotificationActionUseCase,
    private val setFlashlightAlert: SetFlashlightAlertUseCase,
    private val testFlashlight: TestFlashlightUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PermissionsUiState())
    val uiState: StateFlow<PermissionsUiState> = _uiState.asStateFlow()

    private val _events = Channel<PermissionsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** Se llama al abrir la pantalla y cada vez que el usuario vuelve de Ajustes o de un diálogo. */
    fun refresh() {
        viewModelScope.launch {
            val status = getPermissionsStatus()
            _uiState.update {
                it.copy(
                    notificationsEnabled = status.notificationsEnabled,
                    exactAlarmsAllowed = status.exactAlarmsAllowed,
                    batteryUnrestricted = status.batteryUnrestricted,
                    flashlightAvailable = status.flashlightAvailable,
                    flashlightEnabled = status.flashlightEnabled,
                )
            }
        }
    }

    fun onNotificationsClick(shouldShowRationale: Boolean) {
        viewModelScope.launch {
            val event = when (resolveNotificationAction(shouldShowRationale)) {
                NotificationAction.REQUEST_PERMISSION -> PermissionsEvent.RequestNotificationPermission
                NotificationAction.OPEN_SETTINGS -> PermissionsEvent.OpenNotificationSettings
            }
            _events.send(event)
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        refresh()
        if (!granted) {
            _uiState.update { it.copy(message = "Sin avisos no podremos recordarte tus tomas.") }
        }
    }

    fun onExactAlarmsClick() {
        viewModelScope.launch { _events.send(PermissionsEvent.OpenExactAlarmSettings) }
    }

    fun onBatteryClick() {
        viewModelScope.launch { _events.send(PermissionsEvent.OpenBatterySettings) }
    }

    fun onFlashlightToggle(enabled: Boolean) {
        if (!_uiState.value.flashlightAvailable) return
        viewModelScope.launch {
            _uiState.update { it.copy(flashlightEnabled = enabled) }

            if (setFlashlightAlert(enabled) is AppResult.Failure) {
                _uiState.update {
                    it.copy(message = "Se guardó en tu celular, pero no se pudo sincronizar con tu cuenta.")
                }
            }
            // Si el usuario sale de la pantalla durante el destello, la corrutina se cancela y la linterna se apaga
            if (enabled && !testFlashlight()) {
                _uiState.update {
                    it.copy(message = "No pudimos encender la linterna. Cierra otras apps que la usen e inténtalo de nuevo.")
                }
            }
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(message = null) }
}