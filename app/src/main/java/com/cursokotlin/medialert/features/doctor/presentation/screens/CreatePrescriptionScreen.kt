package com.cursokotlin.medialert.features.doctor.presentation.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.doctor.presentation.utils.BiometricAuthenticator
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.CreatePrescriptionStep
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.CreatePrescriptionUiState
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.CreatePrescriptionViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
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

private val ALLOWED_INTERVALS = listOf(4, 6, 8, 12, 24)

@Composable
fun CreatePrescriptionRoute(
    onBack: () -> Unit,
    onPrescriptionCreated: () -> Unit,
    onSessionExpired: () -> Unit,
    viewModel: CreatePrescriptionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) onSessionExpired()
    }

    LaunchedEffect(uiState.createdSuccessfully) {
        if (uiState.createdSuccessfully) onPrescriptionCreated()
    }

    when (uiState.step) {
        CreatePrescriptionStep.FORM -> CreatePrescriptionFormScreen(
            uiState = uiState,
            onBack = onBack,
            onMedicationChange = viewModel::onMedicationChange,
            onDoseChange = viewModel::onDoseChange,
            onIntervalSelected = viewModel::onIntervalSelected,
            onDurationChange = viewModel::onDurationChange,
            onInstructionsChange = viewModel::onInstructionsChange,
            onProceedToSign = viewModel::proceedToSign,
        )
        CreatePrescriptionStep.SIGN -> SignPrescriptionScreen(
            uiState = uiState,
            onBackToForm = viewModel::backToForm,
            onBiometricSuccess = viewModel::onBiometricSuccess,
            onBiometricError = viewModel::onBiometricError,
            onOpenPasswordDialog = viewModel::openPasswordDialog,
            onDismissPasswordDialog = viewModel::dismissPasswordDialog,
            onEmailChange = viewModel::onDoctorEmailChange,
            onPasswordChange = viewModel::onDoctorPasswordChange,
            onConfirmPassword = viewModel::confirmWithPassword,
        )
    }
}

@Composable
private fun CreatePrescriptionFormScreen(
    uiState: CreatePrescriptionUiState,
    onBack: () -> Unit,
    onMedicationChange: (String) -> Unit,
    onDoseChange: (String) -> Unit,
    onIntervalSelected: (Int) -> Unit,
    onDurationChange: (Int) -> Unit,
    onInstructionsChange: (String) -> Unit,
    onProceedToSign: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDark, Navy))),
    ) {
        DoctorFlowHeader(
            title = "Nueva receta",
            subtitle = "Para: ${uiState.patientName}",
            pillText = "Prescripción",
            pillIconRes = R.drawable.ic_prescription,
            onBack = onBack,
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Surface0,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
            ) {
                Box(
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(HandleGray)
                        .align(Alignment.CenterHorizontally),
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, OutlineGray),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Medicamento", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                            OutlinedTextField(
                                value = uiState.medication,
                                onValueChange = onMedicationChange,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Ej. Ibuprofeno", color = InkMuted, fontSize = 14.sp) },
                                leadingIcon = {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_pill),
                                        contentDescription = null,
                                        tint = InkMuted,
                                        modifier = Modifier.size(18.dp),
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = FieldFill,
                                    unfocusedContainerColor = FieldFill,
                                    focusedBorderColor = Blue600,
                                    unfocusedBorderColor = OutlineGray,
                                ),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Dosis por toma", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                            OutlinedTextField(
                                value = uiState.dose,
                                onValueChange = onDoseChange,
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("Ej. 400 mg (1 tableta)", color = InkMuted, fontSize = 14.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = FieldFill,
                                    unfocusedContainerColor = FieldFill,
                                    focusedBorderColor = Blue600,
                                    unfocusedBorderColor = OutlineGray,
                                ),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Intervalo entre tomas", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ALLOWED_INTERVALS.forEach { hours ->
                                    val selected = uiState.intervalHours == hours
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onIntervalSelected(hours) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) Blue600 else FieldFill,
                                        border = BorderStroke(1.dp, if (selected) Blue600 else OutlineGray),
                                    ) {
                                        Text(
                                            text = "$hours h",
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            textAlign = TextAlign.Center,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) Color.White else InkDark,
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Duración del tratamiento", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    StepperButton(
                                        iconRes = R.drawable.ic_minus,
                                        bg = FieldFill,
                                        tint = InkDark,
                                        onClick = { onDurationChange(-1) },
                                    )
                                    Text(
                                        text = if (uiState.durationDays == 1) "1 día" else "${uiState.durationDays} días",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkDark,
                                    )
                                    StepperButton(
                                        iconRes = R.drawable.ic_plus,
                                        bg = Blue600,
                                        tint = Color.White,
                                        onClick = { onDurationChange(+1) },
                                    )
                                }

                                Surface(shape = RoundedCornerShape(12.dp), color = CyanTile) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text("Total estimado", fontSize = 10.sp, color = CyanIcon)
                                        Text(
                                            text = "${uiState.estimatedTotalDoses} tomas",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyanIcon,
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Indicaciones médicas", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = InkDark)
                                Text("${uiState.instructions.length} / 500", fontSize = 11.sp, color = InkMuted)
                            }
                            OutlinedTextField(
                                value = uiState.instructions,
                                onValueChange = onInstructionsChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                placeholder = {
                                    Text("Tomar después de los alimentos con abundante agua.", color = InkMuted, fontSize = 13.sp)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = FieldFill,
                                    unfocusedContainerColor = FieldFill,
                                    focusedBorderColor = Blue600,
                                    unfocusedBorderColor = OutlineGray,
                                ),
                            )
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = AmberTile,
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_alert),
                                    contentDescription = null,
                                    tint = AmberIcon,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column {
                                    Text(
                                        text = "Las recetas no se editan",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberIcon,
                                    )
                                    Text(
                                        text = "Si hay un error, se cancela y se emite otra.",
                                        fontSize = 11.sp,
                                        color = AmberIcon,
                                    )
                                }
                            }
                        }

                        uiState.formError?.let {
                            Text(it, color = ErrorRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(Navy, Blue600)))
                        .clickable(onClick = onProceedToSign)
                        .padding(horizontal = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Firmar con huella y emitir",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_fingerprint),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SignPrescriptionScreen(
    uiState: CreatePrescriptionUiState,
    onBackToForm: () -> Unit,
    onBiometricSuccess: () -> Unit,
    onBiometricError: (String) -> Unit,
    onOpenPasswordDialog: () -> Unit,
    onDismissPasswordDialog: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPassword: () -> Unit,
) {
    val activity = LocalContext.current as? FragmentActivity

    val launchBiometric = {
        if (activity != null) {
            BiometricAuthenticator.authenticate(
                activity = activity,
                onSuccess = onBiometricSuccess,
                onUsePassword = onOpenPasswordDialog,
                onError = onBiometricError,
            )
        } else {
            onBiometricError("No se pudo iniciar el lector biométrico. Usa tu contraseña.")
        }
    }

    LaunchedEffect(Unit) {
        launchBiometric()
    }

    if (uiState.showPasswordDialog) {
        AlertDialog(
            onDismissRequest = onDismissPasswordDialog,
            title = { Text("Confirmar con contraseña", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ingresa las credenciales de tu cuenta médica para firmar y emitir la receta.",
                        fontSize = 13.sp,
                        color = InkMuted,
                    )
                    OutlinedTextField(
                        value = uiState.doctorEmail,
                        onValueChange = onEmailChange,
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = uiState.doctorPassword,
                        onValueChange = onPasswordChange,
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    uiState.passwordError?.let {
                        Text(it, color = ErrorRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isVerifyingPassword,
                    onClick = onConfirmPassword,
                ) {
                    Text(
                        text = if (uiState.isVerifyingPassword) "Verificando..." else "Confirmar y emitir",
                        color = Blue600,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissPasswordDialog) {
                    Text("Cancelar", color = InkMuted)
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDark, Navy))),
    ) {
        DoctorFlowHeader(
            title = "Firma con huella",
            subtitle = "Confirma tu identidad para emitir la receta",
            pillText = "Firma segura",
            pillIconRes = R.drawable.ic_shield,
            onBack = onBackToForm,
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = Surface0,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(HandleGray),
                )

                // Resumen de la receta
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, OutlineGray),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BlueTile),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_prescription),
                                contentDescription = null,
                                tint = Blue600,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "${uiState.medication.trim()} · ${uiState.dose.trim()}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkDark,
                            )
                            Text(
                                text = "Cada ${uiState.intervalHours} h · ${uiState.durationDays} días · ${uiState.estimatedTotalDoses} tomas",
                                fontSize = 12.sp,
                                color = InkMuted,
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_user),
                                    contentDescription = null,
                                    tint = Blue600,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Paciente: ${uiState.patientName}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Blue600,
                                )
                            }
                        }
                    }
                }

                // Tarjeta del sensor de huella
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, OutlineGray),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(132.dp)
                                .clip(CircleShape)
                                .background(BlueSoft.copy(alpha = 0.45f))
                                .clickable(enabled = !uiState.isSubmitting) { launchBiometric() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(BlueTile),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(CircleShape)
                                        .background(Blue600),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (uiState.isSubmitting) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 3.dp,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_fingerprint),
                                            contentDescription = "Toca para firmar con huella",
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))

                        Text(
                            text = "Toca el sensor de huella",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tu firma queda registrada en la receta.",
                            fontSize = 12.sp,
                            color = InkMuted,
                        )
                        Spacer(Modifier.height(12.dp))

                        val isError = uiState.signError != null
                        Surface(
                            shape = CircleShape,
                            color = if (isError) Color(0xFFFEE2E2) else BlueSoft,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isError) ErrorRed else Blue600),
                                )
                                Text(
                                    text = when {
                                        uiState.isSubmitting -> "Emitiendo receta..."
                                        uiState.signError != null -> uiState.signError
                                        else -> "Esperando lectura"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isError) ErrorRed else Blue600,
                                )
                            }
                        }
                    }
                }

                // Botón alternativo: Contraseña
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clickable(enabled = !uiState.isSubmitting, onClick = onOpenPasswordDialog),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.2.dp, Blue600),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_lock),
                            contentDescription = null,
                            tint = Blue600,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Contraseña",
                            color = Blue600,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                TextButton(
                    onClick = onBackToForm,
                    modifier = Modifier.padding(bottom = 16.dp),
                ) {
                    Text(
                        text = "Cancelar y volver a la receta",
                        color = InkMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorFlowHeader(
    title: String,
    subtitle: String,
    pillText: String,
    pillIconRes: Int,
    onBack: () -> Unit,
) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_left),
                        contentDescription = "Volver",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.14f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(pillIconRes),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(pillText, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
private fun StepperButton(
    iconRes: Int,
    bg: Color,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
    }
}