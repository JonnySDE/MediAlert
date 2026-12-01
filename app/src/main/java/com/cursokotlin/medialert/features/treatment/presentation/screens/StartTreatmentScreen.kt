package com.cursokotlin.medialert.features.treatment.presentation.screens

import androidx.compose.foundation.BorderStroke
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
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(state.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkDark)
                    Text(state.schedule, fontSize = 13.sp, color = InkMuted)
                    state.instructions?.let {
                        Spacer(Modifier.height(10.dp))
                        Text("INDICACIONES DEL MÉDICO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Blue600)
                        Text(it, fontSize = 13.sp, color = InkDark)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("¿Cuándo tomarás la primera dosis?", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InkDark)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeOption("Ahora mismo", null, state.mode == StartMode.NOW, Modifier.weight(1f)) { onModeChange(StartMode.NOW) }
                ModeOption("Elegir hora", state.customLabel, state.mode == StartMode.CUSTOM, Modifier.weight(1f)) { showPicker = true }
            }
            Spacer(Modifier.height(16.dp))
            Text("Vista previa del primer día (${state.totalDoses} tomas en total)", fontSize = 13.sp, color = InkMuted)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.firstDay.forEach { hour ->
                    Surface(shape = CircleShape, color = BlueSoft) {
                        Text(hour, color = Blue600, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(state.endLabel, fontSize = 13.sp, color = InkDark)
            Spacer(Modifier.height(4.dp))
            Text("Se necesita internet para activar el tratamiento.", fontSize = 12.sp, color = InkMuted)
            state.errorMessage?.let {
                Spacer(Modifier.height(10.dp))
                Text(it, fontSize = 13.sp, color = ErrorRed)
            }
        }
        Button(
            onClick = onConfirm,
            enabled = !state.isSubmitting && !state.alreadyStarted,
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue600),
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Text(if (state.alreadyStarted) "Este tratamiento ya inició" else "Confirmar y activar alarmas", fontWeight = FontWeight.SemiBold)
            }
        }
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
private fun ModeOption(title: String, detail: String?, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) BlueSoft else Color.White,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Blue600 else OutlineGray),
    ) {
        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Blue600 else InkDark)
            detail?.let { Text(it, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkDark) }
        }
    }
}
