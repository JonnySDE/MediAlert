package com.cursokotlin.medialert.features.permissions.presentation.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.auth.presentation.components.AuthHeader
import com.cursokotlin.medialert.features.auth.presentation.components.AuthSheet
import com.cursokotlin.medialert.features.auth.presentation.components.GradientButton
import com.cursokotlin.medialert.features.permissions.presentation.components.ActionPill
import com.cursokotlin.medialert.features.permissions.presentation.components.ActiveBadge
import com.cursokotlin.medialert.features.permissions.presentation.components.PermissionCard
import com.cursokotlin.medialert.features.permissions.presentation.components.PermissionsProgress
import com.cursokotlin.medialert.features.permissions.presentation.utils.findActivity
import com.cursokotlin.medialert.features.permissions.presentation.utils.openBatterySettings
import com.cursokotlin.medialert.features.permissions.presentation.utils.openExactAlarmSettings
import com.cursokotlin.medialert.features.permissions.presentation.utils.openNotificationSettings
import com.cursokotlin.medialert.features.permissions.presentation.viewmodels.PermissionsEvent
import com.cursokotlin.medialert.features.permissions.presentation.viewmodels.PermissionsUiState
import com.cursokotlin.medialert.features.permissions.presentation.viewmodels.PermissionsViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueTile
import com.cursokotlin.medialert.ui.theme.GreenTile
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.PurpleIcon
import com.cursokotlin.medialert.ui.theme.PurpleTile
import com.cursokotlin.medialert.ui.theme.SuccessGreen

@Composable
fun PermissionsRoute(
    onContinue: () -> Unit,
    viewModel: PermissionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> viewModel.onNotificationPermissionResult(granted) }

    // Al volver de Ajustes o de un diálogo del sistema se revisa de nuevo cada permiso
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                PermissionsEvent.RequestNotificationPermission ->
                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                PermissionsEvent.OpenNotificationSettings -> context.openNotificationSettings()
                PermissionsEvent.OpenExactAlarmSettings -> context.openExactAlarmSettings()
                PermissionsEvent.OpenBatterySettings -> context.openBatterySettings()
            }
        }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onMessageShown()
        }
    }

    // Esta pantalla se abre justo después del registro: Atrás equivale a "Configurar más tarde"
    BackHandler(onBack = onContinue)

    PermissionsScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBack = onContinue,
        onNotificationsClick = {
            val activity = context.findActivity()
            val canAskAgain = activity != null && ActivityCompat.shouldShowRequestPermissionRationale(
                activity,
                Manifest.permission.POST_NOTIFICATIONS,
            )
            viewModel.onNotificationsClick(shouldShowRationale = canAskAgain)
        },
        onExactAlarmsClick = viewModel::onExactAlarmsClick,
        onBatteryClick = viewModel::onBatteryClick,
        onFlashlightToggle = viewModel::onFlashlightToggle,
        onContinue = onContinue,
    )
}

@Composable
fun PermissionsScreen(
    state: PermissionsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onNotificationsClick: () -> Unit,
    onExactAlarmsClick: () -> Unit,
    onBatteryClick: () -> Unit,
    onFlashlightToggle: (Boolean) -> Unit,
    onContinue: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(NavyDark, Navy, Blue600)))
                .statusBarsPadding(),
        ) {
            AuthHeader(
                title = "Activa tus avisos",
                subtitle = "Para no perder ninguna toma",
                leadingIconRes = R.drawable.ic_arrow_left,
                chipText = "Configuración",
                chipIconRes = R.drawable.ic_settings,
                onLeadingClick = onBack,
            )
            AuthSheet(
                modifier = Modifier.weight(1f),
                footer = {
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        GradientButton(
                            text = "Continuar a mis tomas",
                            onClick = onContinue,
                            trailingIconRes = R.drawable.ic_arrow_right,
                        )
                        TextButton(onClick = onContinue) {
                            Text(
                                "Configurar más tarde",
                                color = InkMuted,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
            ) {
                PermissionsProgress(ready = state.readyCount, total = state.totalCount)

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PermissionCard(
                        iconRes = R.drawable.ic_bell,
                        tileColor = GreenTile,
                        iconTint = SuccessGreen,
                        title = "Notificaciones",
                        description = "Responde Tomar, Posponer u Omitir desde el aviso, con un toque.",
                        ready = state.notificationsEnabled,
                    ) {
                        if (state.notificationsEnabled) ActiveBadge()
                        else ActionPill("Activar", onNotificationsClick)
                    }

                    PermissionCard(
                        iconRes = R.drawable.ic_alarm_clock,
                        tileColor = BlueTile,
                        iconTint = Blue600,
                        title = "Alarmas exactas",
                        description = "El recordatorio suena en el minuto indicado, aun sin internet.",
                        ready = state.exactAlarmsAllowed,
                    ) {
                        if (state.exactAlarmsAllowed) ActiveBadge()
                        else ActionPill("Activar", onExactAlarmsClick)
                    }

                    PermissionCard(
                        iconRes = R.drawable.ic_battery,
                        tileColor = PurpleTile,
                        iconTint = PurpleIcon,
                        title = "Sin restricción de batería",
                        description = "Evita que el ahorro de energía detenga tus alarmas.",
                        ready = state.batteryUnrestricted,
                    ) {
                        if (state.batteryUnrestricted) ActiveBadge()
                        else ActionPill("Permitir", onBatteryClick)
                    }

                    PermissionCard(
                        iconRes = R.drawable.ic_flashlight,
                        tileColor = AmberTile,
                        iconTint = AmberIcon,
                        title = "Alerta con linterna",
                        description = if (state.flashlightAvailable) {
                            "Destella el flash al sonar una toma. Opcional, útil con poco volumen."
                        } else {
                            "Tu celular no tiene flash, así que esta alerta no está disponible."
                        },
                        ready = state.flashlightAvailable && state.flashlightEnabled,
                    ) {
                        Switch(
                            checked = state.flashlightEnabled,
                            onCheckedChange = onFlashlightToggle,
                            enabled = state.flashlightAvailable,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Blue600,
                            ),
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        ) { data -> Snackbar(snackbarData = data) }
    }
}