package com.cursokotlin.medialert.features.treatment.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientBottomBar
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.features.treatment.presentation.models.DoseItemUi
import com.cursokotlin.medialert.features.treatment.presentation.models.DoseKind
import com.cursokotlin.medialert.features.treatment.presentation.models.NextDoseUi
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.TodayUiState
import com.cursokotlin.medialert.features.treatment.presentation.viewmodels.TodayViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.GreenTile
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.SuccessGreen
import com.cursokotlin.medialert.ui.theme.Surface0

private val RedTile = Color(0xFFFEE2E2)

@Composable
fun TodayRoute(
    onSessionExpired: () -> Unit,
    onTabClick: (PatientTab) -> Unit,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) onSessionExpired()
    }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    TodayScreen(
        state = state,
        snackbar = snackbar,
        onRetry = viewModel::refresh,
        onAnswer = viewModel::onAnswer,
        onSeePrescriptions = { onTabClick(PatientTab.PRESCRIPTIONS) },
        onTabClick = onTabClick,
    )
}

@Composable
fun TodayScreen(
    state: TodayUiState,
    snackbar: SnackbarHostState,
    onRetry: () -> Unit,
    onAnswer: (String, DoseAction) -> Unit,
    onSeePrescriptions: () -> Unit,
    onTabClick: (PatientTab) -> Unit,
) {
    Scaffold(
        containerColor = Surface0,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { PatientBottomBar(selected = PatientTab.TODAY, onTabClick = onTabClick) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyDark, Navy, Blue600)))
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {
            TodayHeader(state)

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Surface0,
            ) {
                Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(HandleGray)
                            .align(Alignment.CenterHorizontally),
                    )

                    if (state.showOfflineBanner) {
                        OfflineBanner(
                            title = if (state.isOffline) "Sin conexión · datos guardados" else "No se pudo actualizar",
                            detail = if (state.isOffline) {
                                "Tus respuestas se enviarán al volver la red."
                            } else {
                                state.syncError.orEmpty()
                            },
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when {
                            state.showLoading -> LoadingState()
                            state.showError -> ErrorState(
                                message = state.syncError.orEmpty(),
                                code = state.syncErrorCode,
                                onRetry = onRetry,
                            )
                            state.showEmpty -> EmptyState(onSeePrescriptions)
                            else -> TodayContent(state, onAnswer)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayHeader(state: TodayUiState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_alarm_clock),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Text("Mis tomas", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Tus tomas de hoy", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        val count = when (state.totalCount) {
            0 -> "sin tomas"
            1 -> "1 toma hoy"
            else -> "${state.totalCount} tomas hoy"
        }
        Text(
            text = if (state.dateLabel.isBlank()) count else "${state.dateLabel} · $count",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun TodayContent(state: TodayUiState, onAnswer: (String, DoseAction) -> Unit) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        state.nextDose?.let { next ->
            item(key = "next") { NextDoseCard(next, onAnswer) }
        }
        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tomas del día", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
                Text("${state.takenCount} de ${state.totalCount}", fontSize = 12.sp, color = InkMuted)
            }
        }
        items(state.doses, key = { it.id }) { DoseRow(it) }
    }
}

@Composable
private fun NextDoseCard(next: NextDoseUi, onAnswer: (String, DoseAction) -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineGray),
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(next.headline, color = Blue600, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Surface(shape = CircleShape, color = BlueSoft) {
                    Text(
                        text = next.relative,
                        color = Blue600,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(next.title, color = InkDark, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(next.detail, color = InkMuted, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onAnswer(next.id, DoseAction.TAKE) },
                    enabled = next.canAnswer,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue600),
                ) { Text("Tomar") }
                OutlinedButton(
                    onClick = { onAnswer(next.id, DoseAction.POSTPONE) },
                    enabled = next.canAnswer && next.canPostpone,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Posponer", maxLines = 1) }
                OutlinedButton(
                    onClick = { onAnswer(next.id, DoseAction.SKIP) },
                    enabled = next.canAnswer,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) { Text("Omitir", maxLines = 1) }
            }
        }
    }
}

@Composable
private fun DoseRow(item: DoseItemUi) {
    val (chipColor, chipText) = when (item.kind) {
        DoseKind.TAKEN -> GreenTile to SuccessGreen
        DoseKind.MISSED -> RedTile to ErrorRed
        DoseKind.SKIPPED, DoseKind.POSTPONED -> AmberTile to AmberIcon
        DoseKind.NOW -> Blue600 to Color.White
        DoseKind.UPCOMING -> BlueSoft to Blue600
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (item.kind == DoseKind.NOW) Blue600 else OutlineGray),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.width(52.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(item.time, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = InkDark)
                Text(item.amPm, fontSize = 11.sp, color = InkMuted)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(item.subtitle, fontSize = 12.sp, color = InkMuted, maxLines = 2)
            }
            Spacer(Modifier.width(8.dp))
            Surface(shape = CircleShape, color = chipColor) {
                Text(
                    text = item.statusLabel,
                    color = chipText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun OfflineBanner(title: String, detail: String) {
    Surface(shape = RoundedCornerShape(14.dp), color = AmberTile) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_wifi_off),
                contentDescription = null,
                tint = AmberIcon,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                Text(detail, fontSize = 12.sp, color = InkMuted)
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = Blue600)
        Spacer(Modifier.height(12.dp))
        Text("Cargando tus tomas…", color = InkMuted, fontSize = 14.sp)
    }
}

@Composable
private fun EmptyState(onSeePrescriptions: () -> Unit) {
    CenteredMessage(
        iconTint = Blue600,
        iconBackground = BlueSoft,
        icon = R.drawable.ic_check,
        title = "No tienes tomas hoy",
        detail = "Cuando inicies un tratamiento, tus horarios aparecerán aquí.",
        action = "Ver mis recetas",
        onAction = onSeePrescriptions,
    )
}

@Composable
private fun ErrorState(message: String, code: String?, onRetry: () -> Unit) {
    CenteredMessage(
        iconTint = ErrorRed,
        iconBackground = RedTile,
        icon = R.drawable.ic_wifi_off,
        title = "No pudimos cargar tus tomas",
        detail = message,
        action = "Reintentar",
        onAction = onRetry,
        footnote = code?.let { "Código de error: $it" },
    )
}

@Composable
private fun CenteredMessage(
    iconTint: Color,
    iconBackground: Color,
    icon: Int,
    title: String,
    detail: String,
    action: String,
    onAction: () -> Unit,
    footnote: String? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(64.dp).clip(CircleShape).background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkDark, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(detail, fontSize = 13.sp, color = InkMuted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onAction,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue600),
        ) { Text(action) }
        footnote?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, fontSize = 11.sp, color = InkMuted)
        }
    }
}
