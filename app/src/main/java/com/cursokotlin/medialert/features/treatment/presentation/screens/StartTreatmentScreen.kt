package com.cursokotlin.medialert.features.treatment.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.cursokotlin.medialert.features.auth.presentation.components.GradientButton
import com.cursokotlin.medialert.features.treatment.presentation.components.IconTile
import com.cursokotlin.medialert.features.treatment.presentation.components.InfoBanner
import com.cursokotlin.medialert.features.treatment.presentation.components.InfoTile
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientCard
import com.cursokotlin.medialert.features.treatment.presentation.components.SectionLabel
import com.cursokotlin.medialert.ui.theme.SuccessGreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.treatment.presentation.components.LoadingState
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.StartMode
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.StartTreatmentEvent
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.StartTreatmentUiState
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.StartTreatmentViewModel
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray

@Composable
fun StartTreatmentRoute(
    onBack: () -> Unit,
    onStarted: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: StartTreatmentViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.events.collect { if (it is StartTreatmentEvent.Started) onStarted() }
    }
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }
    StartTreatmentScreen(state, onBack, viewModel::onModeChange, viewModel::onCustomTime, viewModel::onConfirm)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartTreatmentScreen(
    state: StartTreatmentUiState,
    onBack: () -> Unit,
    onModeChange: (StartMode) -> Unit,
    onCustomTime: (Int, Int) -> Unit,
    onConfirm: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    PatientSheetScaffold(
        chip = "Programar",
        chipIcon = R.drawable.ic_alarm_clock,
        title = "Iniciar tratamiento",
        subtitle = "Elige la hora de tu primera toma",
        snackbar = snackbar,
        onBack = onBack,
    ) {
        if (state.loading) {
            LoadingState("Cargando la receta…")
            return@PatientSheetScaffold
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            PatientCard {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(R.drawable.ic_pill, BlueSoft, Blue600, size = 48.dp, iconSize = 22.dp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(state.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkDark)
                            Text(state.schedule, fontSize = 13.sp, color = Blue600, fontWeight = FontWeight.Medium)
                        }
                    }
                    state.instructions?.let {
                        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = OutlineGray)
                        SectionLabel("Indicaciones del médico")
                        Text(it, fontSize = 13.sp, color = InkDark)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("¿Cuándo tomarás la primera dosis?", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InkDark)
            Spacer(Modifier.height(10.dp))
            // Selector de dos opciones, como en el Figma
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(OutlineGray.copy(alpha = 0.6f)).padding(4.dp),
            ) {
                Segment("Ahora mismo", state.mode == StartMode.NOW, Modifier.weight(1f)) { onModeChange(StartMode.NOW) }
                Segment("Elegir hora", state.mode == StartMode.CUSTOM, Modifier.weight(1f)) { showPicker = true }
            }
            Spacer(Modifier.height(12.dp))
            // Hora de la primera toma; al tocarla se puede cambiar
            PatientCard(borderColor = Blue600, borderWidth = 1.5.dp, modifier = Modifier.clickable { showPicker = true }) {
                Row(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Primera toma", fontSize = 12.sp, color = InkMuted)
                        Text(
                            text = if (state.mode == StartMode.CUSTOM) state.customLabel else state.firstDay.firstOrNull().orEmpty(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark,
                        )
                    }
                    IconTile(R.drawable.ic_edit, BlueSoft, Blue600, size = 40.dp, iconSize = 18.dp)
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionLabel("Primer día · ${state.totalDoses} tomas en total")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.firstDay.forEachIndexed { index, hour ->
                    val first = index == 0
                    Surface(shape = CircleShape, color = if (first) Blue600 else BlueSoft) {
                        Text(
                            hour,
                            color = if (first) Color.White else Blue600,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(R.drawable.ic_check), null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(state.endLabel, fontSize = 13.sp, color = SuccessGreen, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(14.dp))
            InfoBanner(
                icon = R.drawable.ic_info,
                text = "Se necesita internet para activar el tratamiento",
                background = InfoTile,
                color = Blue600,
                detail = "Después las alarmas suenan aunque no tengas red.",
            )
            state.errorMessage?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, fontSize = 13.sp, color = ErrorRed)
            }
        }
        GradientButton(
            text = if (state.alreadyStarted) "Este tratamiento ya inició" else "Confirmar y activar alarmas",
            onClick = onConfirm,
            trailingIconRes = R.drawable.ic_bell,
            enabled = !state.isSubmitting && !state.alreadyStarted,
            isLoading = state.isSubmitting,
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
        )
    }

    if (showPicker) {
        val pickerState = rememberTimePickerState(initialHour = state.customHour, initialMinute = state.customMinute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Hora de la primera toma") },
            text = { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TimePicker(state = pickerState) } },
            confirmButton = {
                TextButton(onClick = {
                    showPicker = false
                    onCustomTime(pickerState.hour, pickerState.minute)
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun Segment(title: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) Color.White else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
    ) {
        Text(
            title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Blue600 else InkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 10.dp),
        )
    }
}
