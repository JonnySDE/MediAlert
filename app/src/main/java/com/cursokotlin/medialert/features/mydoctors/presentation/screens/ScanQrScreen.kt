package com.cursokotlin.medialert.features.mydoctors.presentation.screens

import android.Manifest
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.core.hardware.camera.presentation.CameraPreviewView
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.ScanQrUiState
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.ScanQrViewModel
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.ScanStep
import com.cursokotlin.medialert.features.permissions.presentation.utils.findActivity
import com.cursokotlin.medialert.features.permissions.presentation.utils.openAppSettings
import com.cursokotlin.medialert.features.treatment.presentation.components.LoadingState
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray

private val ScannerBackground = Color(0xFF0B1220)

@Composable
fun ScanQrRoute(
    onBack: () -> Unit,
    onLinked: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: ScanQrViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var rationaleBefore by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onPermissionResult(granted, rationaleBefore, context.shouldExplainCamera())
    }
    val askPermission = {
        rationaleBefore = context.shouldExplainCamera()
        viewModel.onPermissionDialogShown()
        launcher.launch(Manifest.permission.CAMERA)
    }

    // La cámara solo está abierta mientras se ve esta pantalla
    LifecycleStartEffect(Unit) {
        viewModel.onVisible()
        onStopOrDispose { viewModel.onHidden() }
    }
    LaunchedEffect(state.step) { if (state.step == ScanStep.ASK_PERMISSION) askPermission() }
    LaunchedEffect(Unit) { viewModel.linked.collect { onLinked() } }
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }

    if (state.step == ScanStep.SCANNING) {
        ScannerContent(state, onBack, viewModel::onToggleTorch, viewModel::onRetry)
    } else {
        CameraPermissionContent(state.step, onBack, askPermission, context::openAppSettings)
    }
}

private fun Context.shouldExplainCamera(): Boolean =
    findActivity()?.shouldShowRequestPermissionRationale(Manifest.permission.CAMERA) ?: false

@Composable
private fun ScannerContent(
    state: ScanQrUiState,
    onBack: () -> Unit,
    onToggleTorch: () -> Unit,
    onRetry: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(ScannerBackground)) {
        state.preview?.let { CameraPreviewView(it, Modifier.fillMaxSize()) }

        Column(Modifier.fillMaxSize().systemBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = Modifier.fillMaxWidth().background(ScannerBackground.copy(alpha = 0.72f)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = "Regresar", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        "Escanear QR", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                Text("Apunta al código que muestra tu médico", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier.size(250.dp).clip(RoundedCornerShape(28.dp)).border(BorderStroke(3.dp, Color.White), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (state.isLinking || (state.preview == null && state.errorMessage == null)) CircularProgressIndicator(color = Color.White)
            }
            Spacer(Modifier.height(16.dp))
            val instruction = when {
                state.isLinking -> "Vinculando con tu médico…"
                state.errorMessage != null -> state.errorMessage
                state.hint != null -> state.hint
                else -> "Centra el código dentro del marco"
            }
            Surface(shape = RoundedCornerShape(14.dp), color = ScannerBackground.copy(alpha = 0.8f), modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    instruction, color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Column(
                modifier = Modifier.fillMaxWidth().background(ScannerBackground.copy(alpha = 0.72f)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (state.errorMessage != null) {
                    PrimaryButton("Volver a escanear", onClick = onRetry)
                    Spacer(Modifier.height(10.dp))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (state.hasTorch && state.preview != null) {
                        ScannerButton(if (state.torchOn) "Apagar linterna" else "Linterna", Modifier.weight(1f), onToggleTorch)
                    }
                    ScannerButton("Escribir código", Modifier.weight(1f), onBack)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "El QR caduca en 15 minutos y solo puede usarse una vez.",
                    color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ScannerButton(text: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
    ) { Text(text, color = Color.White, fontSize = 14.sp, maxLines = 1) }
}

@Composable
private fun CameraPermissionContent(
    step: ScanStep,
    onBack: () -> Unit,
    onAskPermission: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    PatientSheetScaffold(
        chip = "Permiso",
        chipIcon = R.drawable.ic_shield,
        title = "Escanear QR",
        subtitle = "Necesitamos acceso a tu cámara",
        snackbar = snackbar,
        onBack = onBack,
    ) {
        when (step) {
            ScanStep.DENIED -> PermissionCard(
                title = "Permite el uso de la cámara",
                detail = "La usamos solo para leer el QR de tu médico. No tomamos ni guardamos fotos.",
                steps = emptyList(),
                action = "Permitir cámara",
                onAction = onAskPermission,
                onTypeCode = onBack,
            )
            ScanStep.DENIED_PERMANENTLY -> PermissionCard(
                title = "Activa la cámara en Ajustes",
                detail = "Rechazaste el permiso y Android ya no nos deja volver a pedirlo.",
                steps = listOf("Toca “Abrir ajustes”", "Entra a Permisos › Cámara", "Elige “Permitir solo con la app en uso”"),
                action = "Abrir ajustes",
                onAction = onOpenSettings,
                onTypeCode = onBack,
            )
            else -> LoadingState("Esperando el permiso de la cámara…")
        }
    }
}

@Composable
private fun PermissionCard(
    title: String,
    detail: String,
    steps: List<String>,
    action: String,
    onAction: () -> Unit,
    onTypeCode: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(72.dp).clip(CircleShape).background(AmberTile), contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.ic_qr), contentDescription = null, tint = AmberIcon, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkDark, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(detail, fontSize = 14.sp, color = InkMuted, textAlign = TextAlign.Center)
        if (steps.isNotEmpty()) {
            Spacer(Modifier.height(18.dp))
            Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    steps.forEachIndexed { index, step ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(28.dp).clip(CircleShape).background(BlueSoft), contentAlignment = Alignment.Center) {
                                Text("${index + 1}", color = Blue600, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(step, fontSize = 14.sp, color = InkDark)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        PrimaryButton(action, onClick = onAction)
        TextButton(onClick = onTypeCode) { Text("Escribir el código", color = Blue600) }
    }
}
