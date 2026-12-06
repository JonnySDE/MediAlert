package com.cursokotlin.medialert.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.domain.usecases.GetSessionUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Por dónde abre la app: inicio de sesión, o directo a la pantalla de quien ya había entrado. */
enum class StartDestination { LOGIN, PATIENT, DOCTOR }

@HiltViewModel
class StartDestinationViewModel @Inject constructor(
    private val getSessionUser: GetSessionUserUseCase,
) : ViewModel() {

    /** null mientras se lee la sesión guardada (es casi inmediato). */
    private val _start = MutableStateFlow<StartDestination?>(null)
    val start: StateFlow<StartDestination?> = _start.asStateFlow()

    init {
        viewModelScope.launch {
            _start.value = when (getSessionUser()?.role) {
                Role.PATIENT -> StartDestination.PATIENT
                Role.DOCTOR -> StartDestination.DOCTOR
                null -> StartDestination.LOGIN
            }
        }
    }
}
