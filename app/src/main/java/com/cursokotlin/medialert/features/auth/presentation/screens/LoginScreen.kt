package com.cursokotlin.medialert.features.auth.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.presentation.components.AuthHeader
import com.cursokotlin.medialert.features.auth.presentation.components.LabeledField
import com.cursokotlin.medialert.features.auth.presentation.components.RoleCard
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.LoginEvent
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.LoginUiState
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.LoginViewModel
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.SuccessGreen
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import com.cursokotlin.medialert.features.auth.presentation.components.GradientButton
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.BlueTile
import com.cursokotlin.medialert.ui.theme.CyanIcon
import com.cursokotlin.medialert.ui.theme.CyanTile
import com.cursokotlin.medialert.ui.theme.GreenTile
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.InkMuted

@Composable
fun LoginRoute(
    onNavigateToRegister: () -> Unit,
    onLoggedIn: (Role) -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LoginEvent.LoggedIn -> onLoggedIn(event.role)
            }
        }
    }

    LoginScreen(
        state = state,
        onRoleSelected = viewModel::onRoleSelected,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePassword = viewModel::onTogglePasswordVisibility,
        onLoginClick = viewModel::onLoginClick,
        onNavigateToRegister = onNavigateToRegister,
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onRoleSelected: (Role) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onLoginClick: () -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDark, Navy, Blue600)))
            .statusBarsPadding(),
    ) {
        AuthHeader(
            title = "MediAlert",
            subtitle = "Tus tratamientos, siempre a tiempo",
            leadingIconRes = R.drawable.ic_heart,
            chipText = "Control clínico",
            chipIconRes = R.drawable.ic_shield,
            showStatusDot = true,
        )
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.fillMaxSize()) {
                // Barra de arrastre del sheet
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .align(Alignment.CenterHorizontally)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(HandleGray),
                )
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column {
                        Text("Iniciar sesión", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Elige tu perfil e ingresa tus datos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RoleCard(
                            modifier = Modifier.weight(1f),
                            title = "Paciente",
                            subtitle = "Mis tomas",
                            iconRes = R.drawable.ic_user,
                            tileColor = BlueTile,
                            iconTint = Blue600,
                            selected = state.selectedRole == Role.PATIENT,
                            onClick = { onRoleSelected(Role.PATIENT) },
                        )
                        RoleCard(
                            modifier = Modifier.weight(1f),
                            title = "Médico",
                            subtitle = "Mis pacientes",
                            iconRes = R.drawable.ic_stethoscope,
                            tileColor = CyanTile,
                            iconTint = CyanIcon,
                            selected = state.selectedRole == Role.DOCTOR,
                            onClick = { onRoleSelected(Role.DOCTOR) },
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LabeledField(
                                label = "Correo electrónico",
                                value = state.email,
                                onValueChange = onEmailChange,
                                leadingIconRes = R.drawable.ic_mail,
                                error = state.emailError,
                                keyboardType = KeyboardType.Email,
                            )
                            LabeledField(
                                label = "Contraseña",
                                value = state.password,
                                onValueChange = onPasswordChange,
                                leadingIconRes = R.drawable.ic_lock,
                                error = state.passwordError,
                                keyboardType = KeyboardType.Password,
                                isPassword = true,
                                passwordVisible = state.passwordVisible,
                                onTogglePassword = onTogglePassword,
                            )

                            state.errorMessage?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }

                            GradientButton(
                                text = "Iniciar sesión",
                                onClick = onLoginClick,
                                trailingIconRes = R.drawable.ic_arrow_right,
                                isLoading = state.isLoading,
                            )
                        }
                    }

                    // Quita este `if` si quieres que la tarjeta se vea también con Médico.
                    if (state.selectedRole == Role.PATIENT) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(GreenTile),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_plus),
                                        contentDescription = null,
                                        tint = SuccessGreen,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text("¿Eres paciente nuevo?", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        "Crea tu cuenta en un minuto",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Surface(
                                    onClick = onNavigateToRegister,
                                    shape = RoundedCornerShape(50),
                                    color = BlueSoft,
                                ) {
                                    Text(
                                        "Crear cuenta",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        color = Blue600,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}