package com.cursokotlin.medialert.features.treatment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.treatment.domain.entities.PrescriptionFilter
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObservePrescriptionsUseCase
import com.cursokotlin.medialert.features.treatment.domain.usecases.SyncTreatmentsUseCase
import com.cursokotlin.medialert.features.treatment.presentation.mappers.PrescriptionCardUi
import com.cursokotlin.medialert.features.treatment.presentation.mappers.PrescriptionFormatter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

data class PrescriptionsUiState(
    val pending: List<PrescriptionCardUi> = emptyList(),
    val inProgress: List<PrescriptionCardUi> = emptyList(),
    val isSyncing: Boolean = true,
    val syncError: String? = null,
    val isOffline: Boolean = false,
    val sessionExpired: Boolean = false,
) {
    private val isEmptyList: Boolean get() = pending.isEmpty() && inProgress.isEmpty()
    val showLoading: Boolean get() = isSyncing && isEmptyList
    val showError: Boolean get() = !isSyncing && syncError != null && isEmptyList
    val showEmpty: Boolean get() = !isSyncing && syncError == null && isEmptyList
    val showOfflineBanner: Boolean get() = syncError != null && !isEmptyList
}

@HiltViewModel
class PrescriptionsViewModel @Inject constructor(
    private val observePrescriptions: ObservePrescriptionsUseCase,
    private val syncTreatments: SyncTreatmentsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PrescriptionsUiState())
    val uiState: StateFlow<PrescriptionsUiState> = _uiState.asStateFlow()

    private val zone = ZoneId.systemDefault()

    init {
        viewModelScope.launch {
            observePrescriptions(PrescriptionFilter.ACTIVE).collect { list ->
                val (pending, inProgress) = list.map { PrescriptionFormatter.card(it, zone) }.partition { it.pendingStart }
                _uiState.update { it.copy(pending = pending, inProgress = inProgress) }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            when (val result = syncTreatments()) {
                is AppResult.Success -> _uiState.update { it.copy(isSyncing = false, syncError = null, isOffline = false) }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isSyncing = false,
                        syncError = result.error.toMessage(),
                        isOffline = result.error == AppError.Network,
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
        }
    }
}
