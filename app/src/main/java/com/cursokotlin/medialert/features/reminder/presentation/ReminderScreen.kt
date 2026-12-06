package com.cursokotlin.medialert.features.reminder.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.SuccessGreen

// Azul claro del texto "Pospuesta 1 de 3 veces" en el Figma
private val SoftBlueText = Color(0xFFBFDBFE)

@Composable
fun ReminderRoute(onClose: () -> Unit, viewModel: ReminderViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.closed.collect { onClose() } }
    ReminderScreen(state, viewModel::onAnswer, viewModel::onFlashlightToggle)
}

/** Pantalla completa que aparece sobre el bloqueo cuando suena una toma (Figma: Recordatorio de toma). */
@Composable
fun ReminderScreen(
    state: ReminderUiState,
    onAnswer: (DoseAction) -> Unit,
    onFlashlightToggle: (Boolean) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(NavyDark, Navy, Blue600))),
    ) {
        BackgroundRings()
        if (state.loading) {
            CircularProgressIndicator(color = Color.White, modifier = Modifier.align(Alignment.Center))
            return@Box
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TopChip()
            Spacer(Modifier.weight(1f))
            PillBadge()
            Spacer(Modifier.height(20.dp))
            Text(state.time, color = Color.White, fontSize = 46.sp, fontWeight = FontWeight.Bold)
            Text(state.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            if (state.detail.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(state.detail, color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, textAlign = TextAlign.Center)
            }
            if (state.flashlightAvailable) {
                Spacer(Modifier.height(24.dp))
                FlashlightCard(state.flashlightOn, onFlashlightToggle)
            }
            Spacer(Modifier.weight(1f))

            AnswerButton(
                text = "Tomar",
                icon = R.drawable.ic_check,
                background = Color.White,
                content = SuccessGreen,
                border = null,
                enabled = !state.isAnswering,
                onClick = { onAnswer(DoseAction.TAKE) },
            )
            Spacer(Modifier.height(12.dp))
            AnswerButton(
                text = "Posponer 15 min",
                icon = R.drawable.ic_alarm_clock,
                background = Color.White.copy(alpha = 0.16f),
                content = Color.White,
                border = null,
                enabled = !state.isAnswering && state.canPostpone,
                onClick = { onAnswer(DoseAction.POSTPONE) },
            )
            Spacer(Modifier.height(12.dp))
            AnswerButton(
                text = "Omitir",
                icon = R.drawable.ic_remove_circle,
                background = Color.Transparent,
                content = SoftBlueText,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                enabled = !state.isAnswering,
                onClick = { onAnswer(DoseAction.SKIP) },
            )

            Spacer(Modifier.height(24.dp))
            state.postponedLabel?.let {
                Text(it, color = SoftBlueText, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            Text(state.deadlineLabel, color = SoftBlueText.copy(alpha = 0.85f), fontSize = 13.sp, textAlign = TextAlign.Center)
            state.errorMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = Color(0xFFFECACA), fontSize = 13.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Círculos decorativos del fondo, como los arcos del encabezado del médico y del paciente. */
@Composable
private fun BackgroundRings() {
    Canvas(Modifier.fillMaxSize()) {
        val ring = Color.White.copy(alpha = 0.06f)
        drawCircle(ring, radius = size.width * 0.33f, center = Offset(size.width * 0.88f, size.height * 0.07f), style = Stroke(18.dp.toPx()))
        drawCircle(ring, radius = size.width * 0.13f, center = Offset(size.width * 0.88f, size.height * 0.07f), style = Stroke(1.5.dp.toPx()))
        drawCircle(ring, radius = size.width * 0.2f, center = Offset(size.width * 0.14f, size.height * 0.24f), style = Stroke(18.dp.toPx()))
    }
}

@Composable
private fun TopChip() {
    Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_bell), contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Recordatorio de toma", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Pastilla dentro de tres círculos, cada uno un poco más transparente. */
@Composable
private fun PillBadge() {
    Box(
        Modifier.size(236.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(184.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.size(132.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(painterResource(R.drawable.ic_pill), contentDescription = null, tint = Color.White, modifier = Modifier.size(54.dp))
            }
        }
    }
}

@Composable
private fun FlashlightCard(on: Boolean, onToggle: (Boolean) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_flashlight), contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Alerta con linterna", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text("Se apaga al responder", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
            }
            Switch(
                checked = on,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Blue600,
                    uncheckedTrackColor = Color.White.copy(alpha = 0.2f),
                    uncheckedThumbColor = Color.White,
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
private fun AnswerButton(
    text: String,
    @DrawableRes icon: Int,
    background: Color,
    content: Color,
    border: BorderStroke?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(shape)
            .background(background)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.5f),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, color = content, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}
