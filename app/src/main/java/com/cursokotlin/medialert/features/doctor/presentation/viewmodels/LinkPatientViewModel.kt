package com.cursokotlin.medialert.features.doctor.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.features.doctor.domain.usescases.GenerateLinkCodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LinkPatientViewModel @Inject constructor(
    private val generateLinkCodeUseCase: GenerateLinkCodeUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LinkPatientUiState())
    val uiState: StateFlow<LinkPatientUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        generateNewCode()
    }

    fun generateNewCode() {
        timerJob?.cancel()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, sessionExpired = false) }
            when (val result = generateLinkCodeUseCase()) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            code = result.data.code,
                            remainingSeconds = result.data.validSeconds,
                        )
                    }
                    startCountdown(result.data.validSeconds)
                }
                is AppResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sessionExpired = result.error == AppError.SessionExpired,
                            errorMessage = when (result.error) {
                                AppError.Network -> "Sin conexión a internet. Verifica tu red."
                                AppError.SessionExpired -> "Tu sesión expiró. Vuelve a iniciar sesión."
                                AppError.Forbidden, AppError.RoleMismatch -> "No tienes permiso para generar códigos."
                                is AppError.Server -> result.error.message ?: "Error al generar código."
                                else -> "No se pudo generar el código."
                            },
                        )
                    }
                }
            }
        }
    }

    private fun startCountdown(seconds: Int) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1_000L)
                remaining--
                _uiState.update { it.copy(remainingSeconds = remaining) }
            }
        }
    }
}