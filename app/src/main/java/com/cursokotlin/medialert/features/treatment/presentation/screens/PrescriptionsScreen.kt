package com.cursokotlin.medialert.features.treatment.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.treatment.presentation.components.LoadingState
import com.cursokotlin.medialert.features.treatment.presentation.components.MessageState
import com.cursokotlin.medialert.features.treatment.presentation.components.OfflineBanner
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientBottomBar
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.features.treatment.presentation.mappers.PrescriptionCardUi
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.PrescriptionsUiState
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.PrescriptionsViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray

private val RedTile = Color(0xFFFEE2E2)

@Composable
fun PrescriptionsRoute(
    onStartTreatment: (String) -> Unit,
    onSessionExpired: () -> Unit,
    onTabClick: (PatientTab) -> Unit,
    viewModel: PrescriptionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }
    PrescriptionsScreen(state, viewModel::refresh, onStartTreatment, onTabClick)
}

@Composable
fun PrescriptionsScreen(
    state: PrescriptionsUiState,
    onRetry: () -> Unit,
    onStartTreatment: (String) -> Unit,
    onTabClick: (PatientTab) -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    PatientSheetScaffold(
        chip = "Tratamientos",
        chipIcon = R.drawable.ic_prescription,
        title = "Mis recetas",
        subtitle = "${state.pending.size} por iniciar · ${state.inProgress.size} en curso",
        snackbar = snackbar,
        bottomBar = { PatientBottomBar(selected = PatientTab.PRESCRIPTIONS, onTabClick = onTabClick) },
    ) {
        if (state.showOfflineBanner) {
            OfflineBanner(
                title = if (state.isOffline) "Sin conexión · datos guardados" else "No se pudo actualizar",
                detail = if (state.isOffline) "Para iniciar un tratamiento necesitas internet." else state.syncError.orEmpty(),
            )
            Spacer(Modifier.height(12.dp))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.showLoading -> LoadingState("Cargando tus recetas…")
                state.showError -> MessageState(R.drawable.ic_wifi_off, ErrorRed, RedTile, "No pudimos cargar tus recetas",
                    state.syncError.orEmpty(), "Reintentar", onRetry)
                state.showEmpty -> MessageState(R.drawable.ic_prescription, Blue600, BlueSoft, "Aún no tienes recetas",
                    "Cuando tu médico te envíe una receta, aparecerá aquí.", null, {})
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                    if (state.pending.isNotEmpty()) {
                        item { SectionTitle("Por iniciar", "${state.pending.size} nueva${if (state.pending.size == 1) "" else "s"}") }
                        items(state.pending, key = { it.id }) { PendingCard(it, onStartTreatment) }
                    }
                    if (state.inProgress.isNotEmpty()) {
                        item { SectionTitle("En curso", "${state.inProgress.size} activa${if (state.inProgress.size == 1) "" else "s"}") }
                        items(state.inProgress, key = { it.id }) { InProgressCard(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, badge: String) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
        Text(badge, fontSize = 12.sp, color = InkMuted)
    }
}

@Composable
private fun StatusChip(text: String, background: Color, color: Color) {
    Surface(shape = CircleShape, color = background) {
        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

@Composable
private fun PendingCard(item: PrescriptionCardUi, onStartTreatment: (String) -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.weight(1f))
                StatusChip("Por iniciar", AmberTile, AmberIcon)
            }
            Text(item.schedule, fontSize = 13.sp, color = InkMuted)
            Text(item.doctor, fontSize = 12.sp, color = InkMuted)
            item.instructions?.let {
                Spacer(Modifier.height(8.dp))
                Text("“$it”", fontSize = 13.sp, color = InkDark, fontStyle = FontStyle.Italic)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { onStartTreatment(item.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Blue600),
            ) { Text("Iniciar tratamiento") }
        }
    }
}

@Composable
private fun InProgressCard(item: PrescriptionCardUi) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.weight(1f))
                StatusChip("En curso", BlueSoft, Blue600)
            }
            Text(item.schedule, fontSize = 13.sp, color = InkMuted)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Progreso del tratamiento", fontSize = 12.sp, color = InkMuted)
                Text(item.progressLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { item.progress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Blue600,
                trackColor = BlueSoft,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
            )
            item.endLabel?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, fontSize = 12.sp, color = InkMuted)
            }
        }
    }
}
