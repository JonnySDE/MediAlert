package com.cursokotlin.medialert.features.treatment.presentation.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.presentation.components.DangerTile
import com.cursokotlin.medialert.features.treatment.presentation.components.IconTile
import com.cursokotlin.medialert.features.treatment.presentation.components.LoadingState
import com.cursokotlin.medialert.features.treatment.presentation.components.MessageState
import com.cursokotlin.medialert.features.treatment.presentation.components.OfflineBanner
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientBottomBar
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientCard
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.features.treatment.presentation.components.StatusChip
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
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.SuccessGreen

@Composable
fun TodayRoute(
    onSessionExpired: () -> Unit,
    onTabClick: (PatientTab) -> Unit,
    onProfile: () -> Unit,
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
        onProfile = onProfile,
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
    onProfile: () -> Unit,
) {
    val count = when (state.totalCount) {
        0 -> "sin tomas"
        1 -> "1 toma hoy"
        else -> "${state.totalCount} tomas hoy"
    }
    PatientSheetScaffold(
        chip = "Mis tomas",
        chipIcon = R.drawable.ic_alarm_clock,
        title = if (state.userName.isBlank()) "Hola" else "Hola, ${state.userName}",
        subtitle = if (state.dateLabel.isBlank()) count else "${state.dateLabel} · $count",
        snackbar = snackbar,
        onProfile = onProfile,
        bottomBar = { PatientBottomBar(selected = PatientTab.TODAY, onTabClick = onTabClick) },
    ) {
        if (state.showOfflineBanner) {
            OfflineBanner(
                title = if (state.isOffline) "Sin conexión · datos guardados" else "No se pudo actualizar",
                detail = if (state.isOffline) "Tus respuestas se enviarán al volver la red." else state.syncError.orEmpty(),
            )
            Spacer(Modifier.height(12.dp))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.showLoading -> LoadingState("Cargando tus tomas…")
                state.showError -> MessageState(
                    icon = R.drawable.ic_wifi_off,
                    iconTint = ErrorRed,
                    iconBackground = DangerTile,
                    title = "No pudimos cargar tus tomas",
                    detail = state.syncError.orEmpty(),
                    action = "Reintentar",
                    onAction = onRetry,
                    footnote = state.syncErrorCode?.let { "Código de error: $it" },
                )
                state.showEmpty -> MessageState(
                    icon = R.drawable.ic_check,
                    iconTint = Blue600,
                    iconBackground = BlueSoft,
                    title = "No tienes tomas hoy",
                    detail = "Cuando inicies un tratamiento, tus horarios aparecerán aquí.",
                    action = "Ver mis recetas",
                    onAction = onSeePrescriptions,
                )
                else -> TodayContent(state, onAnswer)
            }
        }
    }
}

@Composable
private fun TodayContent(state: TodayUiState, onAnswer: (String, DoseAction) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        state.nextDose?.let { next ->
            item(key = "next") {
                NextDoseCard(next, onAnswer)
                Spacer(Modifier.height(20.dp))
            }
        }
        item(key = "title") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tomas del día", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.weight(1f))
                Text("${state.takenCount} de ${state.totalCount}", fontSize = 12.sp, color = InkMuted)
                Spacer(Modifier.width(8.dp))
                ProgressRing(taken = state.takenCount, total = state.totalCount)
            }
        }
        itemsIndexed(state.doses, key = { _, it -> it.id }) { index, item ->
            TimelineRow(item, isLast = index == state.doses.lastIndex)
        }
    }
}

/** Anillo pequeño junto a "1 de 4". */
@Composable
private fun ProgressRing(taken: Int, total: Int) {
    val fraction = if (total == 0) 0f else taken.toFloat() / total
    Canvas(Modifier.size(22.dp)) {
        val stroke = 3.dp.toPx()
        val inset = stroke / 2
        val arcSize = Size(size.width - stroke, size.height - stroke)
        drawArc(OutlineGray, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
        drawArc(SuccessGreen, -90f, 360f * fraction, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
    }
}

/** Tarjeta azul de la toma que sigue, con Tomar, Posponer y Omitir. */
@Composable
private fun NextDoseCard(next: NextDoseUi, onAnswer: (String, DoseAction) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Navy, Blue600))),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(R.drawable.ic_bell), null, tint = Color.White, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(next.headline, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(next.relative, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(R.drawable.ic_pill, Color.White.copy(alpha = 0.16f), Color.White, size = 48.dp, iconSize = 22.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(next.title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(next.detail, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CardButton(
                    text = "Tomar",
                    icon = R.drawable.ic_check,
                    enabled = next.canAnswer,
                    filled = true,
                    onClick = { onAnswer(next.id, DoseAction.TAKE) },
                    modifier = Modifier.weight(1.3f),
                )
                CardButton(
                    text = "Posponer",
                    icon = R.drawable.ic_clock,
                    enabled = next.canAnswer && next.canPostpone,
                    filled = false,
                    onClick = { onAnswer(next.id, DoseAction.POSTPONE) },
                    modifier = Modifier.weight(1f),
                )
                CardButton(
                    text = "Omitir",
                    icon = R.drawable.ic_cancel,
                    enabled = next.canAnswer,
                    filled = false,
                    onClick = { onAnswer(next.id, DoseAction.SKIP) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Botón de la tarjeta azul: blanco para Tomar y translúcido para los otros dos. */
@Composable
private fun CardButton(
    text: String,
    @DrawableRes icon: Int,
    enabled: Boolean,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val content = if (filled) Blue600 else Color.White
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (filled) Color.White else Color.White.copy(alpha = 0.16f))
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.5f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, tint = content, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, color = content, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

private data class DoseStyle(
    @DrawableRes val icon: Int,
    val tile: Color,
    val tint: Color,
    val chipBackground: Color,
    val chipText: Color,
    val border: Color,
)

private fun DoseKind.style(): DoseStyle = when (this) {
    DoseKind.TAKEN -> DoseStyle(R.drawable.ic_check, GreenTile, SuccessGreen, GreenTile, SuccessGreen, OutlineGray)
    DoseKind.MISSED -> DoseStyle(R.drawable.ic_alert, DangerTile, ErrorRed, DangerTile, ErrorRed, OutlineGray)
    DoseKind.SKIPPED -> DoseStyle(R.drawable.ic_cancel, AmberTile, AmberIcon, AmberTile, AmberIcon, OutlineGray)
    DoseKind.POSTPONED -> DoseStyle(R.drawable.ic_clock, AmberTile, AmberIcon, AmberTile, AmberIcon, OutlineGray)
    DoseKind.NOW -> DoseStyle(R.drawable.ic_bell, Blue600, Color.White, Blue600, Color.White, Blue600)
    DoseKind.UPCOMING -> DoseStyle(R.drawable.ic_pill, BlueSoft, InkMuted, Color(0xFFF1F5F9), InkMuted, OutlineGray)
}

/** Hora a la izquierda, línea vertical y la tarjeta de la toma, como en el Figma. */
@Composable
private fun TimelineRow(item: DoseItemUi, isLast: Boolean) {
    val style = item.kind.style()
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(Modifier.width(52.dp), horizontalAlignment = Alignment.End) {
            Text(item.time, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (item.kind == DoseKind.NOW) Blue600 else InkDark)
            Text(item.amPm, fontSize = 11.sp, color = InkMuted)
        }
        Spacer(Modifier.width(10.dp))
        // Punto y línea que unen las tomas
        Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(6.dp))
            Box(Modifier.size(10.dp).clip(CircleShape).background(if (item.kind == DoseKind.UPCOMING) OutlineGray else style.tint.takeIf { it != Color.White } ?: Blue600))
            if (!isLast) Box(Modifier.width(2.dp).weight(1f).background(OutlineGray))
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f).padding(bottom = 12.dp)) {
            PatientCard(borderColor = style.border, borderWidth = if (item.kind == DoseKind.NOW) 1.5.dp else 1.dp) {
                TimelineCardContent(item, style)
            }
        }
    }
}

@Composable
private fun TimelineCardContent(item: DoseItemUi, style: DoseStyle) {
    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(style.icon, style.tile, style.tint, size = 40.dp, iconSize = 18.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(item.subtitle, fontSize = 12.sp, color = InkMuted, maxLines = 2)
        }
        Spacer(Modifier.width(6.dp))
        ChipSlot { StatusChip(item.statusLabel, style.chipBackground, style.chipText) }
    }
}

@Composable
private fun RowScope.ChipSlot(content: @Composable () -> Unit) {
    Box(Modifier.align(Alignment.CenterVertically)) { content() }
}
