package com.cursokotlin.medialert.features.mydoctors.presentation.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.mydoctors.domain.usecases.SendConsultationUseCase
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.DoctorUi
import com.cursokotlin.medialert.features.mydoctors.presentation.utils.openDialer
import com.cursokotlin.medialert.features.mydoctors.presentation.utils.openEmail
import com.cursokotlin.medialert.features.mydoctors.presentation.utils.openWhatsApp
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.ContactDoctorUiState
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.ContactDoctorViewModel
import com.cursokotlin.medialert.features.treatment.presentation.components.LoadingState
import com.cursokotlin.medialert.features.treatment.presentation.components.MessageState
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.CyanIcon
import com.cursokotlin.medialert.ui.theme.CyanTile
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.GreenTile
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.SuccessGreen

private val RedTile = Color(0xFFFEE2E2)

@Composable
fun ContactDoctorRoute(
    onBack: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: ContactDoctorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }
    LaunchedEffect(state.notice) {
        state.notice?.let {
            snackbar.showSnackbar(it)
            viewModel.onNoticeShown()
        }
    }
    PatientSheetScaffold(
        chip = "Atención médica",
        chipIcon = R.drawable.ic_stethoscope,
        title = "Contactar médico",
        subtitle = "Comunícate con tu especialista",
        snackbar = snackbar,
        onBack = onBack,
    ) {
        val doctor = state.doctor
        when {
            doctor != null -> ContactForm(
                state = state,
                doctor = doctor,
                onEmail = { if (!context.openEmail(doctor.email)) viewModel.onAppNotFound("el correo") },
                onCall = { doctor.phone?.let { if (!context.openDialer(it)) viewModel.onAppNotFound("el teléfono") } },
                onWhatsApp = { doctor.phone?.let { if (!context.openWhatsApp(it)) viewModel.onAppNotFound("WhatsApp") } },
                onPrescriptionSelected = viewModel::onPrescriptionSelected,
                onSubjectChange = viewModel::onSubjectChange,
                onMessageChange = viewModel::onMessageChange,
                onSend = viewModel::onSend,
                modifier = Modifier.weight(1f),
            )
            state.isLoading -> LoadingState("Cargando los datos de tu médico…")
            else -> MessageState(
                R.drawable.ic_wifi_off, ErrorRed, RedTile, "No pudimos cargar los datos",
                state.loadError.orEmpty(), "Reintentar", viewModel::load,
            )
        }
    }
}

@Composable
private fun ContactForm(
    state: ContactDoctorUiState,
    doctor: DoctorUi,
    onEmail: () -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onPrescriptionSelected: (String?) -> Unit,
    onSubjectChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier,
) {
    Column(modifier.imePadding().verticalScroll(rememberScrollState())) {
        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                DoctorHeader(doctor)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val hasPhone = doctor.phone != null
                    ContactOption("Correo", R.drawable.ic_mail, Blue600, BlueSoft, true, Modifier.weight(1f), onEmail)
                    ContactOption("Llamar", R.drawable.ic_phone, CyanIcon, CyanTile, hasPhone, Modifier.weight(1f), onCall)
                    ContactOption("WhatsApp", R.drawable.ic_chat, SuccessGreen, GreenTile, hasPhone, Modifier.weight(1f), onWhatsApp)
                }
                if (doctor.phone == null) {
                    Spacer(Modifier.height(8.dp))
                    Text("Tu médico no registró un teléfono.", fontSize = 12.sp, color = InkMuted)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Enviar consulta rápida", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
                if (doctor.treatments.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Text("¿Sobre qué tratamiento es?", fontSize = 13.sp, color = InkMuted)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.prescriptionId == null,
                            onClick = { onPrescriptionSelected(null) },
                            label = { Text("General") },
                        )
                        doctor.treatments.forEach { treatment ->
                            FilterChip(
                                selected = state.prescriptionId == treatment.prescriptionId,
                                onClick = { onPrescriptionSelected(treatment.prescriptionId) },
                                label = { Text(treatment.title) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.subject,
                    onValueChange = onSubjectChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Motivo de consulta") },
                    singleLine = true,
                    enabled = !state.isSending,
                    isError = state.subjectError != null,
                    supportingText = state.subjectError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.message,
                    onValueChange = onMessageChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Mensaje para el médico") },
                    minLines = 4,
                    maxLines = 8,
                    enabled = !state.isSending,
                    isError = state.messageError != null,
                    supportingText = {
                        Text(state.messageError ?: "${state.message.length} / ${SendConsultationUseCase.MESSAGE_LENGTH.last}")
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(10.dp))
                PrimaryButton("Enviar al médico", enabled = !state.isSending, loading = state.isSending, onClick = onSend)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Si es una emergencia, llama al 911 o acude a urgencias.",
            fontSize = 12.sp, color = InkMuted, modifier = Modifier.padding(bottom = 18.dp),
        )
    }
}

@Composable
private fun ContactOption(
    label: String,
    @DrawableRes icon: Int,
    tint: Color,
    background: Color,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.alpha(if (enabled) 1f else 0.4f),
        shape = RoundedCornerShape(14.dp),
        color = background,
    ) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}
