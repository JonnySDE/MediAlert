package com.cursokotlin.medialert.features.treatment.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray

// Tonos de los estados que usan las pantallas del paciente (mismos del Figma)
val DangerTile = Color(0xFFFEE2E2)
val DangerBorder = Color(0xFFFECACA)
val InfoTile = Color(0xFFE0ECFF)

/**
 * Encabezado azul de las pantallas del paciente, igual al de las pantallas del médico:
 * botón a la izquierda (regresar o perfil), etiqueta a la derecha, título y subtítulo.
 */
@Composable
fun PatientHeader(
    chip: String,
    @DrawableRes chipIcon: Int,
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    onProfile: (() -> Unit)? = null,
) {
    Box(Modifier.fillMaxWidth()) {
        // Arcos decorativos del diseño
        Canvas(Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.85f, size.height * 0.25f)
            drawCircle(Color.White.copy(alpha = 0.05f), radius = size.width * 0.42f, center = center, style = Stroke(1.5.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.04f), radius = size.width * 0.62f, center = center, style = Stroke(1.5.dp.toPx()))
        }
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                when {
                    onBack != null -> HeaderButton(R.drawable.ic_arrow_left, "Regresar", onBack)
                    onProfile != null -> HeaderButton(R.drawable.ic_user, "Mi perfil", onProfile)
                }
                Spacer(Modifier.weight(1f))
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(painterResource(chipIcon), contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Text(chip, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun HeaderButton(@DrawableRes icon: Int, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = description, tint = Color.White, modifier = Modifier.size(19.dp))
    }
}

/** Tarjeta blanca con borde, la base de casi todo el contenido. */
@Composable
fun PatientCard(
    modifier: Modifier = Modifier,
    borderColor: Color = OutlineGray,
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(borderWidth, borderColor),
    ) {
        Column(content = content)
    }
}

/** Cuadro de color con un ícono, como el de cada toma o receta. */
@Composable
fun IconTile(@DrawableRes icon: Int, background: Color, tint: Color, size: Dp = 44.dp, iconSize: Dp = 20.dp) {
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(icon), contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** Etiqueta redonda de estado: "Tomada", "En curso"… Con dot = true lleva un punto, como "• 1 nueva". */
@Composable
fun StatusChip(text: String, background: Color, color: Color, dot: Boolean = false) {
    Surface(shape = CircleShape, color = background) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (dot) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(6.dp))
            }
            Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Título de grupo en mayúsculas pequeñas: "RECORDATORIOS", "CUENTA". */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = InkMuted,
        modifier = modifier.padding(bottom = 8.dp),
    )
}

/** Aviso de una línea con ícono y fondo de color. */
@Composable
fun InfoBanner(@DrawableRes icon: Int, text: String, background: Color, color: Color, detail: String? = null) {
    Surface(shape = RoundedCornerShape(14.dp), color = background, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                detail?.let { Text(it, color = color.copy(alpha = 0.85f), fontSize = 12.sp) }
            }
        }
    }
}
