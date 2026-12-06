package com.cursokotlin.medialert.features.treatment.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.presentation.components.DangerBorder
import com.cursokotlin.medialert.features.treatment.presentation.components.DangerTile
import com.cursokotlin.medialert.features.treatment.presentation.components.IconTile
import com.cursokotlin.medialert.features.treatment.presentation.components.LoadingState
import com.cursokotlin.medialert.features.treatment.presentation.components.MessageState
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientBottomBar
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientCard
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.features.treatment.presentation.components.SectionLabel
import com.cursokotlin.medialert.features.treatment.presentation.components.StatusChip
import com.cursokotlin.medialert.features.treatment.presentation.mappers.AdherenceUi
import com.cursokotlin.medialert.features.treatment.presentation.mappers.DoseLogUi
import com.cursokotlin.medialert.features.treatment.presentation.mappers.PastTreatmentUi
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.HistoryTab
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.HistoryUiState
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.HistoryViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.GreenTile
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.SuccessGreen

@Composable
fun HistoryRoute(
    onSessionExpired: () -> Unit,
    onTabClick: (PatientTab) -> Unit,
    onProfile: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }
    HistoryScreen(state, viewModel::onTabChange, viewModel::refresh, onTabClick, onProfile)
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onTabChange: (HistoryTab) -> Unit,
    onRetry: () -> Unit,
    onTabClick: (PatientTab) -> Unit,
    onProfile: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    PatientSheetScaffold(
        chip = "Seguimiento",
        chipIcon = R.drawable.ic_pulse,
        title = "Historial",
        subtitle = "Tus tratamientos pasados y tus tomas",
        snackbar = snackbar,
        onProfile = onProfile,
        bottomBar = { PatientBottomBar(selected = PatientTab.HISTORY, onTabClick = onTabClick) },
    ) {
        val nothingSaved = state.treatments.isEmpty() && state.doseDays.isEmpty() && state.adherence?.taken == null
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.isSyncing && nothingSaved -> LoadingState("Cargando tu historial…")
                state.syncError != null && nothingSaved -> MessageState(
                    R.drawable.ic_wifi_off, ErrorRed, DangerTile, "No pudimos cargar tu historial",
                    state.syncError, "Reintentar", onRetry,
                )
                else -> HistoryContent(state, onTabChange)
            }
        }
    }
}

@Composable
private fun HistoryContent(state: HistoryUiState, onTabChange: (HistoryTab) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
        state.adherence?.let { item(key = "adherence") { AdherenceCard(it) } }
        item(key = "tabs") { HistoryTabs(state.tab, onTabChange) }
        when (state.tab) {
            HistoryTab.TREATMENTS -> {
                if (state.treatments.isEmpty()) {
                    item(key = "empty") { EmptyText("Aún no tienes tratamientos terminados.") }
                } else {
                    items(state.treatments, key = { it.id }) { PastTreatmentCard(it) }
                    item(key = "footer") {
                        Text(
                            "Las recetas pasadas son de solo lectura",
                            fontSize = 12.sp,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        )
                    }
                }
            }
            HistoryTab.DOSES -> {
                if (state.doseDays.isEmpty()) {
                    item(key = "empty") { EmptyText("Aquí verás las tomas que vayas respondiendo.") }
                } else {
                    state.doseDays.forEach { day ->
                        item(key = "day-${day.label}") { SectionLabel(day.label, Modifier.padding(top = 6.dp)) }
                        items(day.doses, key = { it.id }) { DoseLogRow(it) }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyText(text: String) {
    Text(text, fontSize = 13.sp, color = InkMuted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
}

/** Anillo con el porcentaje de tomas a tiempo y la leyenda de colores. */
@Composable
private fun AdherenceCard(a: AdherenceUi) {
    PatientCard {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(84.dp)) {
                    val stroke = 9.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(GreenTile, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
                    drawArc(SuccessGreen, -90f, 360f * a.fraction, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Text(a.percentageLabel, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = InkDark)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("Cumplimiento", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
                Text(a.summary, fontSize = 12.sp, color = InkMuted)
                Spacer(Modifier.height(8.dp))
                Legend(SuccessGreen, "Tomadas", a.taken)
                Legend(AmberIcon, "Omitidas", a.skipped)
                Legend(ErrorRed, "Perdidas", a.missed)
            }
        }
    }
}

@Composable
private fun Legend(color: Color, label: String, count: Int) {
    Row(Modifier.padding(vertical = 1.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, color = InkMuted, modifier = Modifier.weight(1f))
        Text("$count", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
    }
}

/** "Tratamientos / Registro de tomas", el mismo selector de Iniciar tratamiento. */
@Composable
private fun HistoryTabs(selected: HistoryTab, onTabChange: (HistoryTab) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp).clip(RoundedCornerShape(14.dp)).background(OutlineGray.copy(alpha = 0.6f)).padding(4.dp),
    ) {
        listOf(HistoryTab.TREATMENTS to "Tratamientos", HistoryTab.DOSES to "Registro de tomas").forEach { (tab, title) ->
            val isSelected = tab == selected
            Surface(
                onClick = { onTabChange(tab) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(11.dp),
                color = if (isSelected) Color.White else Color.Transparent,
                shadowElevation = if (isSelected) 1.dp else 0.dp,
            ) {
                Text(
                    title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) Blue600 else InkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp),
                )
            }
        }
    }
}

@Composable
private fun PastTreatmentCard(item: PastTreatmentUi) {
    val color = if (item.cancelled) ErrorRed else SuccessGreen
    val tile = if (item.cancelled) DangerTile else GreenTile
    PatientCard(borderColor = if (item.cancelled) DangerBorder else OutlineGray) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(if (item.cancelled) R.drawable.ic_cancel else R.drawable.ic_check, tile, color)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(6.dp))
                    StatusChip(if (item.cancelled) "Cancelada" else "Finalizada", tile, color)
                }
                Text(item.detail, fontSize = 12.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.dosesLabel, fontSize = 12.sp, color = InkMuted)
            }
            item.adherenceLabel?.let {
                Spacer(Modifier.width(8.dp))
                Text(it, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
            }
        }
    }
}

@Composable
private fun DoseLogRow(item: DoseLogUi) {
    val (icon, tile, tint, label) = when (item.status) {
        DoseStatus.TAKEN -> Quad(R.drawable.ic_check, GreenTile, SuccessGreen, "Tomada")
        DoseStatus.SKIPPED -> Quad(R.drawable.ic_cancel, AmberTile, AmberIcon, "Omitida")
        else -> Quad(R.drawable.ic_alert, DangerTile, ErrorRed, "Perdida")
    }
    PatientCard {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon, tile, tint, size = 40.dp, iconSize = 18.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${item.time} · ${item.detail}", fontSize = 12.sp, color = InkMuted)
            }
            Spacer(Modifier.width(6.dp))
            StatusChip(label, tile, tint)
        }
    }
}

private data class Quad(val icon: Int, val tile: Color, val tint: Color, val label: String)

