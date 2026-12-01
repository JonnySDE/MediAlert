package com.cursokotlin.medialert.features.doctor.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseCount
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseItem
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.PrescriptionDetailUiState
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.PrescriptionDetailViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.CyanIcon
import com.cursokotlin.medialert.ui.theme.CyanTile
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.FieldFill
import com.cursokotlin.medialert.ui.theme.GreenTile
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.StatusGreen
import com.cursokotlin.medialert.ui.theme.SuccessGreen
import com.cursokotlin.medialert.ui.theme.Surface0
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PrescriptionDetailRoute(
    onBack: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: PrescriptionDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) onSessionExpired()
    }

    PrescriptionDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::refresh,
        onRequestCancel = viewModel::requestCancel,
        onDismissCancel = viewModel::dismissCancelDialog,
        onConfirmCancel = viewModel::confirmCancel,
        onClearMessage = viewModel::clearActionMessage,
    )
}

@Composable
fun PrescriptionDetailScreen(
    uiState: PrescriptionDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onRequestCancel: () -> Unit,
    onDismissCancel: () -> Unit,
    onConfirmCancel: () -> Unit,
    onClearMessage: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    if (uiState.showCancelDialog && uiState.detail != null) {
        AlertDialog(
            onDismissRequest = onDismissCancel,
            title = { Text("Cancelar receta", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "¿Seguro que deseas cancelar ${uiState.detail.medication} (${uiState.detail.dose})? " +
                            "Las tomas pendientes se detendrán para el paciente."
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmCancel) {
                    Text("Sí, cancelar", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissCancel) {
                    Text("Volver", color = InkMuted)
                }
            },
        )
    }

    Scaffold(
        containerColor = Surface0,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyDark, Navy)))
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            PrescriptionHeader(detail = uiState.detail, onBack = onBack)

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Surface0,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp)
                        .navigationBarsPadding(),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(HandleGray)
                            .align(Alignment.CenterHorizontally),
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            uiState.isLoading && uiState.detail == null -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center),
                                    color = Blue600,
                                )
                            }
                            uiState.errorMessage != null && uiState.detail == null -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(uiState.errorMessage, color = ErrorRed, fontSize = 14.sp)
                                    TextButton(onClick = onRetry) { Text("Reintentar") }
                                }
                            }
                            uiState.detail != null -> {
                                val detail = uiState.detail
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(bottom = 14.dp),
                                ) {
                                    item {
                                        AdherenceSummaryCard(
                                            adherencePercent = detail.adherencePercent,
                                            doseCount = detail.doseCount,
                                        )
                                    }

                                    item {
                                        StatusAndEndRow(
                                            status = detail.status,
                                            endsAt = detail.endsAt,
                                        )
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Tomas",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = InkDark,
                                            )
                                            Text(
                                                text = "${detail.doseCount.total} en total",
                                                fontSize = 12.sp,
                                                color = InkMuted,
                                            )
                                        }
                                    }

                                    if (detail.doses.isEmpty()) {
                                        item {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(16.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, OutlineGray),
                                            ) {
                                                Text(
                                                    text = "Aún no hay tomas programadas para esta receta.",
                                                    color = InkMuted,
                                                    fontSize = 13.sp,
                                                    modifier = Modifier.padding(18.dp),
                                                )
                                            }
                                        }
                                    } else {
                                        items(detail.doses, key = { it.id }) { dose ->
                                            DoseItemCard(dose = dose)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.detail?.canBeCancelled == true) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clickable(enabled = !uiState.isCancelling, onClick = onRequestCancel),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_cancel),
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (uiState.isCancelling) "Cancelando..." else "Cancelar receta",
                                        color = ErrorRed,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Las recetas emitidas no se editan; se cancelan y se crea otra",
                                fontSize = 11.sp,
                                color = InkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrescriptionHeader(
    detail: PrescriptionDetail?,
    onBack: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.85f, size.height * 0.25f)
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.42f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.04f),
                radius = size.width * 0.62f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_left),
                        contentDescription = "Volver",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_prescription),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                        Text("Receta", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = detail?.let { "${it.medication} ${it.dose}" } ?: "Cargando...",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = detail?.let {
                    "${it.patientName} · cada ${it.intervalHours} h · ${it.durationDays} días"
                } ?: "",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdherenceSummaryCard(
    adherencePercent: Int?,
    doseCount: DoseCount,
) {
    val progress = ((adherencePercent ?: 0) / 100f).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineGray),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = OutlineGray,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                    )
                    drawArc(
                        color = StatusGreen,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = stroke,
                    )
                }
                Text(
                    text = adherencePercent?.let { "$it%" } ?: "—",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen,
                )
            }

            CountColumn(value = doseCount.taken, label = "Tomadas", color = SuccessGreen)
            CountColumn(value = doseCount.skipped, label = "Omitidas", color = AmberIcon)
            CountColumn(value = doseCount.missed, label = "Perdidas", color = ErrorRed)
        }
    }
}

@Composable
private fun CountColumn(value: Int, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 11.sp, color = InkMuted)
    }
}

@Composable
private fun StatusAndEndRow(
    status: PrescriptionStatus,
    endsAt: String?,
) {
    val (bg, fg, label) = when (status) {
        PrescriptionStatus.ACTIVE -> Triple(GreenTile, SuccessGreen, "En curso")
        PrescriptionStatus.PENDING_START -> Triple(CyanTile, CyanIcon, "Por iniciar")
        PrescriptionStatus.FINISHED -> Triple(BlueSoft, Blue600, "Finalizada")
        PrescriptionStatus.CANCELLED -> Triple(Color(0xFFFEE2E2), ErrorRed, "Cancelada")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(shape = CircleShape, color = bg) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(fg),
                )
                Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = fg)
            }
        }

        endsAt?.let {
            Text(
                text = "Termina el ${formatIsoDateTime(it)}",
                fontSize = 12.sp,
                color = InkMuted,
            )
        }
    }
}

@Composable
private fun DoseItemCard(dose: DoseItem) {
    val (iconRes, iconBg, iconTint, badgeBg, badgeText, badgeLabel, subtitle) = when (dose.status) {
        DoseStatus.PENDING -> DoseVisuals(
            R.drawable.ic_clock, FieldFill, InkMuted,
            FieldFill, InkMuted, "Pendiente", "Programada",
        )
        DoseStatus.DUE_NOW -> DoseVisuals(
            R.drawable.ic_bell, BlueSoft, Blue600,
            BlueSoft, Blue600, "Ahora",
            if (dose.snoozes > 0) "Pospuesta (${dose.snoozes})" else "Recordatorio enviado",
        )
        DoseStatus.TAKEN -> DoseVisuals(
            R.drawable.ic_check, GreenTile, SuccessGreen,
            GreenTile, SuccessGreen, "Tomada",
            dose.takenAt?.let { "Tomada a las ${formatIsoTimeOnly(it)}" } ?: "Confirmada",
        )
        DoseStatus.MISSED -> DoseVisuals(
            R.drawable.ic_cancel, Color(0xFFFEE2E2), ErrorRed,
            Color(0xFFFEE2E2), ErrorRed, "Perdida", "Sin respuesta a tiempo",
        )
        DoseStatus.SKIPPED -> DoseVisuals(
            R.drawable.ic_minus, AmberTile, AmberIcon,
            AmberTile, AmberIcon, "Omitida", "Omitida por el paciente",
        )
        DoseStatus.CANCELLED -> DoseVisuals(
            R.drawable.ic_cancel, FieldFill, InkMuted,
            FieldFill, InkMuted, "Cancelada", "Receta cancelada",
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineGray),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatIsoDateTime(dose.scheduledAt),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark,
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = InkMuted,
                )
            }

            Surface(shape = CircleShape, color = badgeBg) {
                Text(
                    text = badgeLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = badgeText,
                )
            }
        }
    }
}

private data class DoseVisuals(
    val iconRes: Int,
    val iconBg: Color,
    val iconTint: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val badgeLabel: String,
    val subtitle: String,
)

private fun formatIsoDateTime(iso: String): String = try {
    val zdt = OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault())
    val fmt = DateTimeFormatter.ofPattern("EEE d MMM · hh:mm a", Locale("es", "MX"))
    zdt.format(fmt).replaceFirstChar { it.uppercase() }
} catch (_: Exception) {
    iso
}

private fun formatIsoTimeOnly(iso: String): String = try {
    val zdt = OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault())
    val fmt = DateTimeFormatter.ofPattern("hh:mm a", Locale("es", "MX"))
    zdt.format(fmt)
} catch (_: Exception) {
    iso
}