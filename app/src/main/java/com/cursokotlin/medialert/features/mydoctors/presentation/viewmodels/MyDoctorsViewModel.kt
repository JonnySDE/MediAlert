package com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.GetMyDoctorsUseCase
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.DoctorUi
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

data class MyDoctorsUiState(
    val doctors: List<DoctorUi> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val sessionExpired: Boolean = false,
) {
    val showLoading: Boolean get() = isLoading && doctors.isEmpty()
    val showError: Boolean get() = !isLoading && errorMessage != null && doctors.isEmpty()
    val showEmpty: Boolean get() = !isLoading && errorMessage == null && doctors.isEmpty()

    /** Falló al actualizar, pero se conserva la última lista. */
    val showBanner: Boolean get() = errorMessage != null && doctors.isNotEmpty()
}

@HiltViewModel
class MyDoctorsViewModel @Inject constructor(
    private val getMyDoctors: GetMyDoctorsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyDoctorsUiState())
    val uiState: StateFlow<MyDoctorsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    /** Se llama cada vez que se entra a la pantalla, por ejemplo después de vincular a un médico. */
    fun refresh() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = getMyDoctors()) {
                is AppResult.Success -> _uiState.update { state ->
                    state.copy(isLoading = false, errorMessage = null, doctors = result.data.map { it.toUi(ZoneId.systemDefault()) })
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.error.toMessage(),
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
        }
    }
}
