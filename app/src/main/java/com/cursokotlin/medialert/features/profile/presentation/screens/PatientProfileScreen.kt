package com.cursokotlin.medialert.features.profile.presentation.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.core.common.openLanding
import com.cursokotlin.medialert.features.profile.presentation.viewmodels.PatientProfileUiState
import com.cursokotlin.medialert.features.profile.presentation.viewmodels.PatientProfileViewModel
import com.cursokotlin.medialert.features.treatment.presentation.components.DangerBorder
import com.cursokotlin.medialert.features.treatment.presentation.components.IconTile
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientCard
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.features.treatment.presentation.components.SectionLabel
import com.cursokotlin.medialert.features.treatment.presentation.components.StatusChip
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.CyanIcon
import com.cursokotlin.medialert.ui.theme.CyanTile
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.FieldFill
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.PurpleIcon
import com.cursokotlin.medialert.ui.theme.PurpleTile

@Composable
fun PatientProfileRoute(
    onBack: () -> Unit,
    onMyDoctors: () -> Unit,
    onPermissions: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: PatientProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(state.loggedOut) { if (state.loggedOut) onLoggedOut() }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    PatientProfileScreen(
        state = state,
        snackbar = snackbar,
        onBack = onBack,
        onVibrationToggle = viewModel::onVibrationToggle,
        onFlashlightToggle = viewModel::onFlashlightToggle,
        onMyDoctors = onMyDoctors,
        onPermissions = onPermissions,
        // Abre la página informativa del proyecto, igual que en el perfil del médico
        onAbout = { uriHandler.openLanding() },
        onLogoutClick = viewModel::onLogoutClick,
        onDismissLogout = viewModel::onDismissLogout,
        onConfirmLogout = viewModel::onConfirmLogout,
    )
}

@Composable
fun PatientProfileScreen(
    state: PatientProfileUiState,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onFlashlightToggle: (Boolean) -> Unit,
    onMyDoctors: () -> Unit,
    onPermissions: () -> Unit,
    onAbout: () -> Unit,
    onLogoutClick: () -> Unit,
    onDismissLogout: () -> Unit,
    onConfirmLogout: () -> Unit,
) {
    if (state.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = onDismissLogout,
            title = { Text("Cerrar sesión", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Se quitarán tus alarmas y los datos guardados en este celular. Para volver a recibirlos, inicia sesión otra vez.",
                    fontSize = 13.sp,
                    color = InkMuted,
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmLogout) { Text("Cerrar sesión", color = ErrorRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = onDismissLogout) { Text("Cancelar", color = InkMuted) }
            },
        )
    }

    PatientSheetScaffold(
        chip = "Paciente",
        chipIcon = R.drawable.ic_user,
        title = "Mi perfil",
        subtitle = "Tu cuenta y cómo te avisamos",
        snackbar = snackbar,
        onBack = onBack,
    ) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            UserCard(state)
            Spacer(Modifier.height(20.dp))

            SectionLabel("Recordatorios")
            PatientCard {
                SwitchRow(
                    icon = R.drawable.ic_vibration,
                    tile = PurpleTile,
                    tint = PurpleIcon,
                    title = "Vibración",
                    detail = "El celular vibra cuando suena una toma",
                    checked = state.vibration,
                    onCheckedChange = onVibrationToggle,
                )
                HorizontalDivider(color = OutlineGray)
                SwitchRow(
                    icon = R.drawable.ic_flashlight,
                    tile = AmberTile,
                    tint = AmberIcon,
                    title = "Alerta con linterna",
                    detail = "La linterna parpadea si no contestas",
                    checked = state.flashlight,
                    onCheckedChange = onFlashlightToggle,
                )
            }
            Spacer(Modifier.height(20.dp))

            SectionLabel("Cuenta")
            PatientCard {
                LinkRow(R.drawable.ic_stethoscope, BlueSoft, Blue600, "Mis médicos", "Vincula o contacta a tu médico", onMyDoctors)
                HorizontalDivider(color = OutlineGray)
                LinkRow(R.drawable.ic_shield, CyanTile, CyanIcon, "Permisos del celular", "Notificaciones, alarmas y batería", onPermissions)
                HorizontalDivider(color = OutlineGray)
                LinkRow(R.drawable.ic_info, FieldFill, InkMuted, "Acerca de MediAlert", "Conoce el proyecto y al equipo", onAbout)
            }
            Spacer(Modifier.height(24.dp))

            OutlinedButton(
                onClick = onLogoutClick,
                enabled = !state.isLoggingOut,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, DangerBorder),
            ) {
                if (state.isLoggingOut) {
                    CircularProgressIndicator(color = ErrorRed, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(painterResource(R.drawable.ic_logout), null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Cerrar sesión", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(
                "MediAlert 1.0 · Tus datos de salud están protegidos",
                fontSize = 11.sp,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun UserCard(state: PatientProfileUiState) {
    PatientCard {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Navy, Blue600))),
                contentAlignment = Alignment.Center,
            ) {
                Text(state.initials, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(state.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(state.email, fontSize = 12.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                StatusChip("Paciente", BlueSoft, Blue600, dot = true)
            }
        }
    }
}

@Composable
private fun SwitchRow(
    @DrawableRes icon: Int,
    tile: Color,
    tint: Color,
    title: String,
    detail: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        IconTile(icon, tile, tint, size = 40.dp, iconSize = 18.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
            Text(detail, fontSize = 12.sp, color = InkMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Blue600),
        )
    }
}

@Composable
private fun LinkRow(@DrawableRes icon: Int, tile: Color, tint: Color, title: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconTile(icon, tile, tint, size = 40.dp, iconSize = 18.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
            Text(detail, fontSize = 12.sp, color = InkMuted)
        }
        Icon(painterResource(R.drawable.ic_chevron_right), null, tint = InkMuted, modifier = Modifier.size(20.dp))
    }
}
