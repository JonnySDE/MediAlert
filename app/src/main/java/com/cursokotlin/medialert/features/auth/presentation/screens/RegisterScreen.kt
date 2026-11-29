package com.cursokotlin.medialert.features.auth.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.auth.presentation.components.AuthHeader
import com.cursokotlin.medialert.features.auth.presentation.components.GradientButton
import com.cursokotlin.medialert.features.auth.presentation.components.LabeledField
import com.cursokotlin.medialert.features.auth.presentation.components.PasswordStrengthBar
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.RegisterEvent
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.RegisterUiState
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.RegisterViewModel
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark

@Composable
fun RegisterRoute(
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                RegisterEvent.Registered -> onRegistered()
            }
        }
    }

    RegisterScreen(
        state = state,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePassword = viewModel::onTogglePasswordVisibility,
        onRegisterClick = viewModel::onRegisterClick,
        onBack = onBack,
        onNavigateToLogin = onNavigateToLogin,
    )
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onRegisterClick: () -> Unit,
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDark, Navy, Blue600)))
            .statusBarsPadding(),
    ) {
        AuthHeader(
            title = "Crear cuenta",
            subtitle = "Regístrate para recibir tus recetas",
            leadingIconRes = R.drawable.ic_arrow_left,
            chipText = "Nuevo paciente",
            chipIconRes = R.drawable.ic_user,
            onLeadingClick = onBack,
        )
        Surface(
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(Modifier.fillMaxSize()) {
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
                        Text("Datos personales", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Completa los 3 campos para crear tu perfil",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                label = "Nombre completo",
                                value = state.name,
                                onValueChange = onNameChange,
                                leadingIconRes = R.drawable.ic_user,
                                error = state.nameError,
                            )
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
                            PasswordStrengthBar(state.passwordStrength)

                            state.errorMessage?.let {
                                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }

                            GradientButton(
                                text = "Crear cuenta",
                                onClick = onRegisterClick,
                                trailingIconRes = R.drawable.ic_check,
                                isLoading = state.isLoading,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "¿Ya tienes cuenta? ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Inicia sesión",
                            modifier = Modifier.clickable(onClick = onNavigateToLogin),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Blue600,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}