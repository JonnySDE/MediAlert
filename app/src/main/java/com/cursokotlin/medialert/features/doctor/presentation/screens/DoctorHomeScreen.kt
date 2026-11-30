package com.cursokotlin.medialert.features.doctor.presentation.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.doctor.domain.entities.LinkedPatient
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.DoctorHomeUiState
import com.cursokotlin.medialert.features.doctor.presentation.viewmodels.DoctorHomeViewModel
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.AmberTile
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.BlueTile
import com.cursokotlin.medialert.ui.theme.CyanIcon
import com.cursokotlin.medialert.ui.theme.CyanTile
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.GreenTile
import com.cursokotlin.medialert.ui.theme.HandleGray
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.Navy
import com.cursokotlin.medialert.ui.theme.NavyDark
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.StatusGreen
import com.cursokotlin.medialert.ui.theme.SuccessGreen
import com.cursokotlin.medialert.ui.theme.Surface0

enum class DoctorTab {
    PATIENTS, ALERTS, PROFILE
}

@Composable
fun DoctorHomeRoute(
    onNavigateToLinkPatient: () -> Unit,
    onPatientClick: (String) -> Unit,
    onSessionExpired: () -> Unit,
    onNavigateToAlerts: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: DoctorHomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    LaunchedEffect(uiState.sessionExpired) {
        if (uiState.sessionExpired) onSessionExpired()
    }

    DoctorHomeScreen(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRetry = viewModel::refresh,
        onNavigateToLinkPatient = onNavigateToLinkPatient,
        onPatientClick = onPatientClick,
        onNavigateToAlerts = onNavigateToAlerts,
        onNavigateToProfile = onNavigateToProfile,
    )
}

@Composable
fun DoctorHomeScreen(
    uiState: DoctorHomeUiState,
    onSearchQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onNavigateToLinkPatient: () -> Unit,
    onPatientClick: (String) -> Unit,
    onNavigateToAlerts: () -> Unit,
    onNavigateToProfile: () -> Unit,
) {
    Scaffold(
        containerColor = Surface0,
        bottomBar = {
            DoctorBottomBar(
                selectedTab = DoctorTab.PATIENTS,
                unreadAlerts = uiState.totalUnreadAlerts,
                onSelectTab = { tab ->
                    when (tab) {
                        DoctorTab.PATIENTS -> Unit
                        DoctorTab.ALERTS -> onNavigateToAlerts()
                        DoctorTab.PROFILE -> onNavigateToProfile()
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
            DoctorHomeHeader(
                doctorName = uiState.doctorName,
                totalPatients = uiState.totalPatients,
                unreadAlerts = uiState.totalUnreadAlerts,
            )

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = Surface0,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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

                    MetricsRow(
                        patientsCount = uiState.totalPatients,
                        activePrescriptions = uiState.totalActivePrescriptions,
                        alertsCount = uiState.totalUnreadAlerts,
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Buscar paciente", color = InkMuted, fontSize = 14.sp) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Blue600,
                            unfocusedBorderColor = OutlineGray,
                        ),
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Mis pacientes",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkDark,
                        )
                        Text(
                            text = "Ordenados por atención",
                            fontSize = 12.sp,
                            color = InkMuted,
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Box(modifier = Modifier.weight(1f)) {
                        when {
                            uiState.isLoading -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.align(Alignment.Center),
                                    color = Blue600,
                                )
                            }
                            uiState.errorMessage != null -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(uiState.errorMessage, color = ErrorRed, fontSize = 14.sp)
                                    TextButton(onClick = onRetry) { Text("Reintentar") }
                                }
                            }
                            uiState.filteredPatients.isEmpty() -> {
                                Text(
                                    text = if (uiState.patients.isEmpty()) {
                                        "Aún no tienes pacientes vinculados."
                                    } else {
                                        "No se encontraron pacientes."
                                    },
                                    color = InkMuted,
                                    fontSize = 14.sp,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                            else -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(bottom = 12.dp),
                                ) {
                                    items(uiState.filteredPatients, key = { it.id }) { patient ->
                                        PatientCard(
                                            patient = patient,
                                            onClick = { onPatientClick(patient.id) },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    LinkNewPatientButton(
                        onClick = onNavigateToLinkPatient,
                        modifier = Modifier.padding(top = 12.dp, bottom = 24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorHomeHeader(
    doctorName: String,
    totalPatients: Int,
    unreadAlerts: Int,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        // Arcos decorativos iguales a los del Login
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
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_user),
                        contentDescription = "Perfil",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_stethoscope),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Panel médico",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = doctorName,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            val alertLabel = if (unreadAlerts == 1) "1 alerta sin leer" else "$unreadAlerts alertas sin leer"
            val patientLabel = if (totalPatients == 1) "1 paciente" else "$totalPatients pacientes"
            Text(
                text = "$patientLabel · $alertLabel",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun MetricsRow(
    patientsCount: Int,
    activePrescriptions: Int,
    alertsCount: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MetricCard(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.ic_patients,
            iconBg = BlueTile,
            iconTint = Blue600,
            value = patientsCount.toString(),
            label = "Pacientes",
        )
        MetricCard(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.ic_prescription,
            iconBg = CyanTile,
            iconTint = CyanIcon,
            value = activePrescriptions.toString(),
            label = "Recetas activas",
        )
        MetricCard(
            modifier = Modifier.weight(1f),
            iconRes = R.drawable.ic_alert,
            iconBg = Color(0xFFFEE2E2),
            iconTint = ErrorRed,
            value = alertsCount.toString(),
            label = "Alertas",
        )
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier,
    @DrawableRes iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    value: String,
    label: String,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineGray),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkDark)
            }
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 11.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PatientCard(
    patient: LinkedPatient,
    onClick: () -> Unit,
) {
    val isCritical = patient.consecutiveMissedDoses > 0
    val isWarning = !isCritical && patient.postponedDoses > 0

    val avatarBg = when {
        isCritical -> Color(0xFFFEE2E2)
        isWarning -> CyanTile
        else -> BlueTile
    }
    val avatarText = when {
        isCritical -> ErrorRed
        isWarning -> CyanIcon
        else -> Blue600
    }
    val badgeBg = when {
        isCritical -> Color(0xFFFEE2E2)
        isWarning -> AmberTile
        else -> GreenTile
    }
    val badgeText = when {
        isCritical -> ErrorRed
        isWarning -> AmberIcon
        else -> SuccessGreen
    }
    val statusText = when {
        patient.consecutiveMissedDoses == 1 -> "1 toma perdida"
        patient.consecutiveMissedDoses > 1 -> "${patient.consecutiveMissedDoses} tomas perdidas"
        patient.postponedDoses == 1 -> "1 toma pospuesta"
        patient.postponedDoses > 1 -> "${patient.postponedDoses} tomas pospuestas"
        else -> "Al día en sus tomas"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (isCritical) ErrorRed.copy(alpha = 0.4f) else OutlineGray),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            if (isCritical) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(ErrorRed),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(avatarBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = patient.initials,
                        color = avatarText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = patient.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val rxText = if (patient.activePrescriptions == 1) {
                        "1 receta activa"
                    } else {
                        "${patient.activePrescriptions} recetas activas"
                    }
                    val subtitle = if (!patient.mainMedication.isNullOrBlank()) {
                        "$rxText · ${patient.mainMedication}"
                    } else {
                        rxText
                    }
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = badgeBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCritical) ErrorRed
                                        else if (isWarning) AmberIcon
                                        else StatusGreen
                                    ),
                            )
                            Text(
                                text = statusText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = badgeText,
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg,
                ) {
                    Text(
                        text = patient.adherencePercent?.let { "$it%" } ?: "—",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeText,
                    )
                }
            }
        }
    }
}

@Composable
private fun LinkNewPatientButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.horizontalGradient(listOf(Navy, Blue600)))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Vincular nuevo paciente",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_qr),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun DoctorBottomBar(
    selectedTab: DoctorTab,
    unreadAlerts: Int,
    onSelectTab: (DoctorTab) -> Unit,
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = Blue600,
        selectedTextColor = Blue600,
        indicatorColor = BlueSoft,
        unselectedIconColor = InkMuted,
        unselectedTextColor = InkMuted,
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 4.dp,
    ) {
        NavigationBarItem(
            selected = selectedTab == DoctorTab.PATIENTS,
            onClick = { onSelectTab(DoctorTab.PATIENTS) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_patients),
                    contentDescription = "Pacientes",
                    modifier = Modifier.size(22.dp),
                )
            },
            label = { Text("Pacientes", fontSize = 11.sp) },
            colors = itemColors,
        )
        NavigationBarItem(
            selected = selectedTab == DoctorTab.ALERTS,
            onClick = { onSelectTab(DoctorTab.ALERTS) },
            icon = {
                BadgedBox(
                    badge = {
                        if (unreadAlerts > 0) {
                            Badge(containerColor = ErrorRed, contentColor = Color.White) {
                                Text(unreadAlerts.toString())
                            }
                        }
                    },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bell),
                        contentDescription = "Alertas",
                        modifier = Modifier.size(22.dp),
                    )
                }
            },
            label = { Text("Alertas", fontSize = 11.sp) },
            colors = itemColors,
        )
        NavigationBarItem(
            selected = selectedTab == DoctorTab.PROFILE,
            onClick = { onSelectTab(DoctorTab.PROFILE) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_user),
                    contentDescription = "Perfil",
                    modifier = Modifier.size(22.dp),
                )
            },
            label = { Text("Perfil", fontSize = 11.sp) },
            colors = itemColors,
        )
    }
}