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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.doctor.domain.entities.DoseCount
import com.cursokotlin.medialert.features.doctor.domain.entities.PatientDetail
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionStatus
import com.cursokotlin.medialert.features.doctor.domain.entities.PrescriptionSummary
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.PatientDetailUiState
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.PatientDetailViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.BlueTile
import com.cursokotlin.medialert.ui.theme.CyanIcon
import com.cursokotlin.medialert.ui.theme.CyanTile
import com.cursokotlin.medialert.ui.theme.ErrorRed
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

@Composable
fun PatientDetailRoute(
    onBack: () -> Unit,
    onViewPrescription: (String) -> Unit,
    onCreatePrescription: (patientId: String, patientName: String) -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: PatientDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) onSessionExpired()
    }

    PatientDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::refresh,
        onViewPrescription = onViewPrescription,
        onRequestCancel = viewModel::requestCancelPrescription,
        onDismissCancel = viewModel::dismissCancelDialog,
        onConfirmCancel = viewModel::confirmCancelPrescription,
        onClearMessage = viewModel::clearActionMessage,
        onCreatePrescription = {
            uiState.patient?.let { onCreatePrescription(it.id, it.name) }
        },
    )
}

@Composable
fun PatientDetailScreen(
    uiState: PatientDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onViewPrescription: (String) -> Unit,
    onRequestCancel: (PrescriptionSummary) -> Unit,
    onDismissCancel: () -> Unit,
    onConfirmCancel: () -> Unit,
    onClearMessage: () -> Unit,
    onCreatePrescription: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    uiState.prescriptionToCancel?.let { target ->
        AlertDialog(
            onDismissRequest = onDismissCancel,
            title = { Text("Cancelar receta", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "¿Seguro que deseas cancelar ${target.medication} (${target.dose})? " +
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
            PatientDetailHeader(
                patient = uiState.patient,
                onBack = onBack,
            )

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
                            uiState.isLoading && uiState.patient == null -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center),
                                    color = Blue600,
                                )
                            }
                            uiState.errorMessage != null && uiState.patient == null -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(uiState.errorMessage, color = ErrorRed, fontSize = 14.sp)
                                    TextButton(onClick = onRetry) { Text("Reintentar") }
                                }
                            }
                            uiState.patient != null -> {
                                val patient = uiState.patient
                                val activeList = patient.activePrescriptions

                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    contentPadding = PaddingValues(bottom = 14.dp),
                                ) {
                                    item {
                                        ComplianceCard(
                                            adherencePercent = patient.adherencePercent,
                                            doseCount = patient.doseCount,
                                        )
                                    }

                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Recetas activas",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = InkDark,
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = BlueSoft,
                                            ) {
                                                val countText = if (activeList.size == 1) "1 receta" else "${activeList.size} recetas"
                                                Text(
                                                    text = countText,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Blue600,
                                                )
                                            }
                                        }
                                    }

                                    if (activeList.isEmpty()) {
                                        item {
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(16.dp),
                                                color = Color.White,
                                                border = BorderStroke(1.dp, OutlineGray),
                                            ) {
                                                Text(
                                                    text = "Este paciente aún no tiene recetas activas.",
                                                    color = InkMuted,
                                                    fontSize = 13.sp,
                                                    modifier = Modifier.padding(20.dp),
                                                )
                                            }
                                        }
                                    } else {
                                        items(activeList, key = { it.id }) { prescription ->
                                            PrescriptionItemCard(
                                                prescription = prescription,
                                                isBusy = uiState.isCancelling,
                                                onViewDoses = { onViewPrescription(prescription.id) },
                                                onCancel = { onRequestCancel(prescription) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Botón Nueva receta
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp, bottom = 20.dp)
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(Navy, Blue600)))
                            .clickable(enabled = uiState.patient != null, onClick = onCreatePrescription)
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Nueva receta",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_plus),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PatientDetailHeader(
    patient: PatientDetail?,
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

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_user),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Paciente",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = patient?.name ?: "Cargando...",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = patient?.email ?: "",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ComplianceCard(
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
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Cumplimiento del tratamiento",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                    )
                    Text(
                        text = "Basado en ${doseCount.resolved} tomas resueltas",
                        fontSize = 12.sp,
                        color = InkMuted,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GreenTile,
                ) {
                    Text(
                        text = adherencePercent?.let { "$it%" } ?: "—",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = SuccessGreen,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = StatusGreen,
                trackColor = OutlineGray,
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                LegendDot(color = StatusGreen, text = "${doseCount.taken} tomadas")
                LegendDot(color = AmberIcon, text = "${doseCount.skipped} omitidas")
                LegendDot(color = ErrorRed, text = "${doseCount.missed} perdidas")
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(text, fontSize = 11.sp, color = InkMuted)
    }
}

@Composable
private fun PrescriptionItemCard(
    prescription: PrescriptionSummary,
    isBusy: Boolean,
    onViewDoses: () -> Unit,
    onCancel: () -> Unit,
) {
    val isPendingStart = prescription.status == PrescriptionStatus.PENDING_START
    val tileBg = if (isPendingStart) CyanTile else BlueTile
    val tileTint = if (isPendingStart) CyanIcon else Blue600
    val badgeBg = if (isPendingStart) CyanTile else GreenTile
    val badgeText = if (isPendingStart) CyanIcon else SuccessGreen
    val statusLabel = if (isPendingStart) "Por iniciar" else "En curso"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineGray),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tileBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pill),
                        contentDescription = null,
                        tint = tileTint,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${prescription.medication} · ${prescription.dose}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Cada ${prescription.intervalHours} h · ${prescription.durationDays} días",
                        fontSize = 12.sp,
                        color = InkMuted,
                    )
                }

                Surface(shape = CircleShape, color = badgeBg) {
                    Text(
                        text = statusLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeText,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            if (isPendingStart) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_clock),
                        contentDescription = null,
                        tint = CyanIcon,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Esperando que el paciente elija su primera toma",
                        fontSize = 12.sp,
                        color = InkMuted,
                    )
                }
            } else {
                val total = prescription.doseCount.total.coerceAtLeast(1)
                val resolved = prescription.doseCount.resolved
                val progress = (resolved.toFloat() / total.toFloat()).coerceIn(0f, 1f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Progreso", fontSize = 12.sp, color = InkMuted)
                    val pct = prescription.adherencePercent?.let { " · $it%" } ?: ""
                    Text(
                        text = "$resolved de ${prescription.doseCount.total} tomas$pct",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SuccessGreen,
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = StatusGreen,
                    trackColor = OutlineGray,
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (!isPendingStart) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onViewDoses),
                        shape = RoundedCornerShape(10.dp),
                        color = BlueSoft,
                        border = BorderStroke(1.dp, Blue600.copy(alpha = 0.25f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_prescription),
                                contentDescription = null,
                                tint = Blue600,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Ver tomas",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Blue600,
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !isBusy, onClick = onCancel),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFEE2E2),
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_cancel),
                            contentDescription = null,
                            tint = ErrorRed,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Cancelar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ErrorRed,
                        )
                    }
                }
            }
        }
    }
}