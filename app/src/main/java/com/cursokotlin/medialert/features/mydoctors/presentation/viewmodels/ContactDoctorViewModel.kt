package com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.medialert.core.common.AppError
import com.cursokotlin.medialert.core.common.AppResult
import com.cursokotlin.medialert.core.common.toMessage
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.GetMyDoctorUseCase
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.SendConsultationUseCase
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.DoctorUi
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import javax.inject.Inject

data class ContactDoctorUiState(
    val doctor: DoctorUi? = null,
    val isLoading: Boolean = true,
    val loadError: String? = null,
    val subject: String = "",
    val message: String = "",
    /** Receta sobre la que se pregunta; null = consulta general. */
    val prescriptionId: String? = null,
    val subjectError: String? = null,
    val messageError: String? = null,
    val isSending: Boolean = false,
    val notice: String? = null,
    val sessionExpired: Boolean = false,
)

@HiltViewModel
class ContactDoctorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMyDoctor: GetMyDoctorUseCase,
    private val sendConsultation: SendConsultationUseCase,
) : ViewModel() {

    private val doctorId: String = checkNotNull(savedStateHandle["doctorId"])

    private val _uiState = MutableStateFlow(ContactDoctorUiState())
    val uiState: StateFlow<ContactDoctorUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            when (val result = getMyDoctor(doctorId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoading = false, doctor = result.data.toUi(ZoneId.systemDefault()))
                }
                is AppResult.Failure -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadError = result.error.toMessage(),
                        sessionExpired = result.error == AppError.SessionExpired,
                    )
                }
            }
        }
    }

    fun onSubjectChange(value: String) = _uiState.update {
        it.copy(subject = value.take(SendConsultationUseCase.SUBJECT_LENGTH.last), subjectError = null)
    }

    fun onMessageChange(value: String) = _uiState.update {
        it.copy(message = value.take(SendConsultationUseCase.MESSAGE_LENGTH.last), messageError = null)
    }

    fun onPrescriptionSelected(id: String?) = _uiState.update { it.copy(prescriptionId = id) }

    /** El celular no tiene una app para correo, llamadas o WhatsApp. */
    fun onAppNotFound(app: String) = _uiState.update { it.copy(notice = "No encontramos una aplicación para abrir $app.") }

    fun onNoticeShown() = _uiState.update { it.copy(notice = null) }

    fun onSend() {
        val state = _uiState.value
        if (state.isSending) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, subjectError = null, messageError = null) }
            when (val result = sendConsultation(doctorId, state.subject, state.message, state.prescriptionId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isSending = false, subject = "", message = "", prescriptionId = null, notice = "Tu consulta se envió a tu médico.")
                }
                is AppResult.Failure -> onSendError(result.error)
            }
        }
    }

    private fun onSendError(error: AppError) = _uiState.update {
        val fields = (error as? AppError.Validation)?.fields.orEmpty()
        val subjectError = fields[SendConsultationUseCase.FIELD_SUBJECT]
        val messageError = fields[SendConsultationUseCase.FIELD_MESSAGE]
        it.copy(
            isSending = false,
            subjectError = subjectError,
            messageError = messageError,
            // Los errores de un campo se muestran en el campo; los demás, en un aviso
            notice = if (subjectError == null && messageError == null) error.toMessage() else null,
            sessionExpired = error == AppError.SessionExpired,
        )
    }
}
