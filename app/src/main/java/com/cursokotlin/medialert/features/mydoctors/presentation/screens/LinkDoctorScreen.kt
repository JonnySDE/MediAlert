package com.cursokotlin.medialert.features.mydoctors.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.cursokotlin.medialert.features.auth.presentation.components.GradientButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.LinkDoctorUiState
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.LinkDoctorViewModel
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray

@Composable
fun LinkDoctorRoute(
    onBack: () -> Unit,
    onOpenCamera: () -> Unit,
    onLinked: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: LinkDoctorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.linked.collect { onLinked() } }
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }
    LinkDoctorScreen(state, onBack, onOpenCamera, viewModel::onCodeChange, viewModel::onSubmit)
}

@Composable
fun LinkDoctorScreen(
    state: LinkDoctorUiState,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    PatientSheetScaffold(
        chip = "Vinculación",
        chipIcon = R.drawable.ic_shield,
        title = "Vincular médico",
        subtitle = "Escanea su QR o escribe el código",
        snackbar = snackbar,
        onBack = onBack,
    ) {
        Column(
            modifier = Modifier.weight(1f).imePadding().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Card {
                Box(Modifier.size(64.dp).clip(CircleShape).background(BlueSoft), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_qr), contentDescription = null, tint = Blue600, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("Escanea el QR de tu médico", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
                Text(
                    "Pídele que abra “Vincular paciente” en su app",
                    fontSize = 13.sp, color = InkMuted, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Abrir cámara", enabled = !state.isSubmitting, icon = R.drawable.ic_camera, onClick = onOpenCamera)
            }
            Text("o", fontSize = 14.sp, color = InkMuted, modifier = Modifier.padding(vertical = 12.dp))
            Card {
                Text("Escribe el código", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
                Text("Son 4 números después de MED-", fontSize = 13.sp, color = InkMuted)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.digits,
                    onValueChange = onCodeChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Código de vinculación") },
                    prefix = { Text("MED-", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkMuted) },
                    placeholder = { Text("0000", fontSize = 22.sp, color = OutlineGray) },
                    textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = InkDark),
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    isError = state.errorMessage != null,
                    supportingText = state.errorMessage?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(Modifier.height(12.dp))
                PrimaryButton("Vincular con mi médico", enabled = state.canSubmit, loading = state.isSubmitting, onClick = onSubmit)
            }
            Text(
                "El código vence en 15 minutos y solo funciona una vez.",
                fontSize = 12.sp,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) { content() }
    }
}

@Composable
internal fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: Int = R.drawable.ic_arrow_right,
    onClick: () -> Unit,
) {
    // Mismo botón con degradado que usan las pantallas del médico y el inicio de sesión
    GradientButton(
        text = text,
        onClick = onClick,
        trailingIconRes = icon,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        isLoading = loading,
    )
}
