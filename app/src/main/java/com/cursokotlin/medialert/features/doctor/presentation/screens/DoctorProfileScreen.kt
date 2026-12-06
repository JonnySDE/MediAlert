package com.cursokotlin.medialert.features.doctor.presentation.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.DoctorProfileUiState
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.DoctorProfileViewModel
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueTile
import com.cursokotlin.medialert.ui.theme.CyanIcon
import com.cursokotlin.medialert.ui.theme.CyanTile
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.FieldFill
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.Surface0

@Composable
fun DoctorProfileRoute(
    onNavigatePatients: () -> Unit,
    onNavigateAlerts: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: DoctorProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.loggedOut, uiState.sessionExpired) {
        if (uiState.loggedOut || uiState.sessionExpired) onLoggedOut()
    }

    DoctorProfileScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onToggleNotifyAlerts = viewModel::toggleNotifyAlerts,
        onToggleNotifyNewPatients = viewModel::toggleNotifyNewPatients,
        onOpenAbout = viewModel::openAboutDialog,
        onDismissAbout = viewModel::dismissAboutDialog,
        onRequestLogout = viewModel::requestLogout,
        onDismissLogout = viewModel::dismissLogoutDialog,
        onConfirmLogout = viewModel::confirmLogout,
        onNavigatePatients = onNavigatePatients,
        onNavigateAlerts = onNavigateAlerts,
    )
}

@Composable
fun DoctorProfileScreen(
    uiState: DoctorProfileUiState,
    onRetry: () -> Unit,
    onToggleNotifyAlerts: (Boolean) -> Unit,
    onToggleNotifyNewPatients: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
    onDismissAbout: () -> Unit,
    onRequestLogout: () -> Unit,
    onDismissLogout: () -> Unit,
    onConfirmLogout: () -> Unit,
    onNavigatePatients: () -> Unit,
    onNavigateAlerts: () -> Unit,
) {
    if (uiState.showAboutDialog) {
        AlertDialog(
            onDismissRequest = onDismissAbout,
            title = { Text("Acerca de MediAlert", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "MediAlert 1.0 · Próximamente podrás conocer al equipo de desarrollo en nuestra página oficial.",
                    fontSize = 13.sp,
                    color = InkMuted,
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissAbout) {
                    Text("Entendido", color = Blue600, fontWeight = FontWeight.Bold)
                }
            },
        )
    }

    if (uiState.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = onDismissLogout,
            title = { Text("Cerrar sesión", fontWeight = FontWeight.Bold) },
            text = { Text("¿Seguro que deseas cerrar tu sesión médica en este dispositivo?") },
            confirmButton = {
                TextButton(onClick = onConfirmLogout) {
                    Text("Sí, salir", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissLogout) {
                    Text("Cancelar", color = InkMuted)
                }
            },
        )
    }

    Scaffold(
        containerColor = Surface0,
        bottomBar = {
            DoctorBottomBar(
                selectedTab = DoctorTab.PROFILE,
                unreadAlerts = uiState.unreadAlerts,
                onSelectTab = { tab ->
                    when (tab) {
                        DoctorTab.PATIENTS -> onNavigatePatients()
                        DoctorTab.ALERTS -> onNavigateAlerts()
                        DoctorTab.PROFILE -> Unit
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
            DoctorProfileHeader()

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Surface0,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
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

                    when {
                        uiState.isLoading && uiState.profile == null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = Blue600)
                            }
                        }
                        uiState.errorMessage != null && uiState.profile == null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(uiState.errorMessage, color = ErrorRed, fontSize = 14.sp)
                                TextButton(onClick = onRetry) { Text("Reintentar") }
                            }
                        }
                        else -> {
                            val profile = uiState.profile

                            // Tarjeta principal del médico
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, OutlineGray),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(CyanTile),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = profile?.initials ?: "DR",
                                            color = CyanIcon,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }

                                    Spacer(Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = profile?.name ?: "Médico",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (!profile?.email.isNullOrBlank()) {
                                            Text(
                                                text = profile?.email.orEmpty(),
                                                fontSize = 12.sp,
                                                color = InkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Surface(shape = CircleShape, color = CyanTile) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_shield),
                                                    contentDescription = null,
                                                    tint = CyanIcon,
                                                    modifier = Modifier.size(13.dp),
                                                )
                                                Text(
                                                    text = "Médico",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = CyanIcon,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(18.dp))

                            Text(
                                text = "NOTIFICACIONES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = InkMuted,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, OutlineGray),
                            ) {
                                Column {
                                    ProfileSwitchRow(
                                        iconRes = R.drawable.ic_bell,
                                        iconBg = Color(0xFFFEE2E2),
                                        iconTint = ErrorRed,
                                        title = "Alertas de seguimiento",
                                        subtitle = "Aviso por 3 tomas perdidas seguidas",
                                        checked = profile?.notifyAlerts ?: true,
                                        onCheckedChange = onToggleNotifyAlerts,
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = OutlineGray,
                                    )
                                    ProfileSwitchRow(
                                        iconRes = R.drawable.ic_patients,
                                        iconBg = BlueTile,
                                        iconTint = Blue600,
                                        title = "Nuevos pacientes",
                                        subtitle = "Cuando alguien se vincula contigo",
                                        checked = profile?.notifyNewPatients ?: true,
                                        onCheckedChange = onToggleNotifyNewPatients,
                                    )
                                }
                            }

                            Spacer(Modifier.height(18.dp))

                            Text(
                                text = "CUENTA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                color = InkMuted,
                                modifier = Modifier.padding(bottom = 8.dp),
                            )

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onOpenAbout),
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, OutlineGray),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(FieldFill),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_shield),
                                            contentDescription = null,
                                            tint = InkMuted,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "Acerca de MediAlert",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InkDark,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "›",
                                        fontSize = 22.sp,
                                        color = InkMuted,
                                    )
                                }
                            }

                            Spacer(Modifier.height(28.dp))

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clickable(enabled = !uiState.isLoggingOut, onClick = onRequestLogout),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, ErrorRed.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_logout),
                                        contentDescription = null,
                                        tint = ErrorRed,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = if (uiState.isLoggingOut) "Cerrando sesión..." else "Cerrar sesión",
                                        color = ErrorRed,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "MediAlert 1.0 · Tus datos de salud están protegidos",
                                fontSize = 11.sp,
                                color = InkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorProfileHeader() {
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
                horizontalArrangement = Arrangement.End,
            ) {
                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_user),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Médico",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Mi perfil",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Cuenta y preferencias",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun ProfileSwitchRow(
    @DrawableRes iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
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
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
            Text(subtitle, fontSize = 12.sp, color = InkMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Blue600,
            ),
        )
    }
}