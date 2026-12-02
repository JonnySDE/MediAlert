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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.doctor.domain.entities.DoctorAlert
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.AlertFilterTab
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.AlertTimeGroup
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.DoctorAlertsUiState
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.DoctorAlertsViewModel
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.FieldFill
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.Surface0
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun DoctorAlertsRoute(
    onNavigatePatients: () -> Unit,
    onNavigateProfile: () -> Unit,
    onOpenPatient: (String) -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: DoctorAlertsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) onSessionExpired()
    }

    DoctorAlertsScreen(
        uiState = uiState,
        onSelectTab = viewModel::selectTab,
        onMarkAsRead = viewModel::markAsRead,
        onOpenPatient = onOpenPatient,
        onRetry = viewModel::refresh,
        onClearMessage = viewModel::clearActionMessage,
        onNavigatePatients = onNavigatePatients,
        onNavigateProfile = onNavigateProfile,
    )
}

@Composable
fun DoctorAlertsScreen(
    uiState: DoctorAlertsUiState,
    onSelectTab: (AlertFilterTab) -> Unit,
    onMarkAsRead: (String) -> Unit,
    onOpenPatient: (String) -> Unit,
    onRetry: () -> Unit,
    onClearMessage: () -> Unit,
    onNavigatePatients: () -> Unit,
    onNavigateProfile: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.actionMessage) {
        uiState.actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    Scaffold(
        containerColor = Surface0,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            DoctorBottomBar(
                selectedTab = DoctorTab.ALERTS,
                unreadAlerts = uiState.unreadCount,
                onSelectTab = { tab ->
                    when (tab) {
                        DoctorTab.PATIENTS -> onNavigatePatients()
                        DoctorTab.ALERTS -> Unit
                        DoctorTab.PROFILE -> onNavigateProfile()
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyDark, Navy)))
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            AlertsHeader(unreadCount = uiState.unreadCount)

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Surface0,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(HandleGray)
                            .align(Alignment.CenterHorizontally),
                    )

                    AlertFilterBar(
                        selected = uiState.selectedTab,
                        unreadCount = uiState.unreadCount,
                        totalCount = uiState.alerts.size,
                        onSelect = onSelectTab,
                    )

                    Spacer(Modifier.height(14.dp))

                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            uiState.isLoading && uiState.alerts.isEmpty() -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center),
                                    color = Blue600,
                                )
                            }
                            uiState.errorMessage != null && uiState.alerts.isEmpty() -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(uiState.errorMessage, color = ErrorRed, fontSize = 14.sp)
                                    TextButton(onClick = onRetry) { Text("Reintentar") }
                                }
                            }
                            uiState.visibleAlerts.isEmpty() -> {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 12.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, OutlineGray),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = if (uiState.selectedTab == AlertFilterTab.UNREAD) {
                                                "No tienes alertas sin leer"
                                            } else {
                                                "Aún no hay alertas registradas"
                                            },
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkDark,
                                        )
                                        Text(
                                            text = "Cuando un paciente pierda tomas seguidas, aparecerá aquí.",
                                            fontSize = 12.sp,
                                            color = InkMuted,
                                        )
                                    }
                                }
                            }
                            else -> {
                                val grouped = remember(uiState.visibleAlerts) {
                                    uiState.visibleAlerts.groupBy { classifyAlertGroup(it.createdAt) }
                                }

                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(bottom = 16.dp),
                                ) {
                                    AlertTimeGroup.entries.forEach { group ->
                                        val list = grouped[group].orEmpty()
                                        if (list.isNotEmpty()) {
                                            item(key = "header_${group.name}") {
                                                Text(
                                                    text = group.label,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 0.8.sp,
                                                    color = InkMuted,
                                                    modifier = Modifier.padding(top = 4.dp),
                                                )
                                            }
                                            items(list, key = { it.id }) { alert ->
                                                AlertItemCard(
                                                    alert = alert,
                                                    isMarking = uiState.markingAlertId == alert.id,
                                                    onMarkAsRead = { onMarkAsRead(alert.id) },
                                                    onOpenPatient = {
                                                        if (alert.patientId.isNotBlank()) {
                                                            onOpenPatient(alert.patientId)
                                                        }
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertsHeader(unreadCount: Int) {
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
            Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f)) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pulse),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Seguimiento",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Alertas",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when (unreadCount) {
                    0 -> "Todo al día con tus pacientes"
                    1 -> "1 alerta sin leer requiere atención"
                    else -> "$unreadCount alertas sin leer requieren atención"
                },
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun AlertFilterBar(
    selected: AlertFilterTab,
    unreadCount: Int,
    totalCount: Int,
    onSelect: (AlertFilterTab) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = FieldFill,
        border = BorderStroke(1.dp, OutlineGray),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterTabItem(
                modifier = Modifier.weight(1f),
                label = "Sin leer ($unreadCount)",
                selected = selected == AlertFilterTab.UNREAD,
                onClick = { onSelect(AlertFilterTab.UNREAD) },
            )
            FilterTabItem(
                modifier = Modifier.weight(1f),
                label = "Todas ($totalCount)",
                selected = selected == AlertFilterTab.ALL,
                onClick = { onSelect(AlertFilterTab.ALL) },
            )
        }
    }
}

@Composable
private fun FilterTabItem(
    modifier: Modifier,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Blue600 else Color.Transparent,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else InkMuted,
            )
        }
    }
}

@Composable
private fun AlertItemCard(
    alert: DoctorAlert,
    isMarking: Boolean,
    onMarkAsRead: () -> Unit,
    onOpenPatient: () -> Unit,
) {
    val borderColor = if (alert.isUnread) ErrorRed.copy(alpha = 0.35f) else OutlineGray

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, borderColor),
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
                        .background(if (alert.isUnread) Color(0xFFFEE2E2) else FieldFill),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_alert),
                        contentDescription = null,
                        tint = if (alert.isUnread) ErrorRed else InkMuted,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = alert.patientName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (alert.isUnread) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ErrorRed),
                            )
                        }
                    }
                    Text(
                        text = "${alert.missedCount} tomas perdidas seguidas",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (alert.isUnread) ErrorRed else InkMuted,
                    )
                }

                Text(
                    text = formatAlertTimestamp(alert.createdAt),
                    fontSize = 11.sp,
                    color = InkMuted,
                )
            }

            if (alert.medication.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_pill),
                        contentDescription = null,
                        tint = Blue600,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = listOf(alert.medication, alert.dose)
                            .filter { it.isNotBlank() }
                            .joinToString(" · "),
                        fontSize = 12.sp,
                        color = InkMuted,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenPatient),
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
                            painter = painterResource(R.drawable.ic_user),
                            contentDescription = null,
                            tint = Blue600,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Ver paciente",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Blue600,
                        )
                    }
                }

                if (alert.isUnread) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !isMarking, onClick = onMarkAsRead),
                        shape = RoundedCornerShape(10.dp),
                        color = FieldFill,
                        border = BorderStroke(1.dp, OutlineGray),
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = InkDark,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isMarking) "Marcando..." else "Marcar leída",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkDark,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun classifyAlertGroup(iso: String): AlertTimeGroup = try {
    val date = OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault()).toLocalDate()
    val today = LocalDate.now()
    val days = ChronoUnit.DAYS.between(date, today)
    when {
        days <= 0L -> AlertTimeGroup.TODAY
        days <= 7L -> AlertTimeGroup.THIS_WEEK
        else -> AlertTimeGroup.OLDER
    }
} catch (_: Exception) {
    AlertTimeGroup.OLDER
}

private fun formatAlertTimestamp(iso: String): String = try {
    val zdt = OffsetDateTime.parse(iso).atZoneSameInstant(ZoneId.systemDefault())
    val fmt = DateTimeFormatter.ofPattern("d MMM · hh:mm a", Locale("es", "MX"))
    zdt.format(fmt)
} catch (_: Exception) {
    iso
}