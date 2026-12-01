package com.cursokotlin.medialert.features.treatment.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.Surface0

/** Estructura común de las pantallas del paciente: encabezado azul y hoja blanca con el contenido. */
@Composable
fun PatientSheetScaffold(
    chip: String,
    @DrawableRes chipIcon: Int,
    title: String,
    subtitle: String,
    snackbar: SnackbarHostState,
    onBack: (() -> Unit)? = null,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(containerColor = Surface0, snackbarHost = { SnackbarHost(snackbar) }, bottomBar = bottomBar) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyDark, Navy, Blue600)))
                .padding(bottom = padding.calculateBottomPadding()),
        ) {
            Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 20.dp, vertical = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f)).clickable(onClick = onBack),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = "Regresar", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(painterResource(chipIcon), contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(chip, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Surface0,
            ) {
                Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp).size(width = 36.dp, height = 4.dp).clip(CircleShape)
                            .background(HandleGray).align(Alignment.CenterHorizontally),
                    )
                    content()
                }
            }
        }
    }
}

@Composable
fun LoadingState(text: String) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = Blue600)
        Spacer(Modifier.height(12.dp))
        Text(text, color = InkMuted, fontSize = 14.sp)
    }
}

/** Estado vacío o de error: ícono, título, explicación y un botón. */
@Composable
fun MessageState(
    @DrawableRes icon: Int,
    iconTint: Color,
    iconBackground: Color,
    title: String,
    detail: String,
    action: String?,
    onAction: () -> Unit,
    footnote: String? = null,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(64.dp).clip(CircleShape).background(iconBackground), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkDark, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(detail, fontSize = 13.sp, color = InkMuted, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            Button(onClick = onAction, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue600)) { Text(action) }
        }
        footnote?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, fontSize = 11.sp, color = InkMuted)
        }
    }
}

/** Aviso amarillo cuando no se pudo actualizar pero hay datos guardados. */
@Composable
fun OfflineBanner(title: String, detail: String) {
    Surface(shape = RoundedCornerShape(14.dp), color = AmberTile) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_wifi_off), contentDescription = null, tint = AmberIcon, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                Text(detail, fontSize = 12.sp, color = InkMuted)
            }
        }
    }
}
