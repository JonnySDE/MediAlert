package com.cursokotlin.medialert.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Blue600,
    onPrimary = Color.White,
    primaryContainer = BlueSoft,
    background = Surface0,
    surface = Color.White,
    onSurface = InkDark,
    onSurfaceVariant = InkMuted,
    outline = OutlineGray,
    error = ErrorRed,
)

@Composable
fun MediAlertTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, typography = Typography, content = content)
}