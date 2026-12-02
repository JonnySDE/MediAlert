package com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.mydoctors.domain.policies.LinkCode
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.LinkDoctorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LinkDoctorUiState(
    /** Solo los 4 números; "MED-" ya está escrito en la pantalla. */
    val digits: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false,
) {
    val canSubmit: Boolean get() = digits.length == LinkCode.DIGITS && !isSubmitting
}

@HiltViewModel
class LinkDoctorViewModel @Inject constructor(
    private val linkDoctor: LinkDoctorUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LinkDoctorUiState())
    val uiState: StateFlow<LinkDoctorUiState> = _uiState.asStateFlow()

    private val _linked = Channel<Unit>(Channel.CONFLATED)
    val linked = _linked.receiveAsFlow()

    // Si se pega el código completo ("MED-8492") se conservan solo sus números
    fun onCodeChange(value: String) = _uiState.update {
        it.copy(digits = value.filter { c -> c in '0'..'9' }.take(LinkCode.DIGITS), errorMessage = null)
    }

    fun onSubmit() {
        val state = _uiState.value
        if (!state.canSubmit) return
        val code = LinkCode.fromTyped(state.digits) ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val result = linkDoctor(code)) {
                is AppResult.Success -> _linked.send(Unit)
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.error.toMessage(),
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
        }
    }
}
