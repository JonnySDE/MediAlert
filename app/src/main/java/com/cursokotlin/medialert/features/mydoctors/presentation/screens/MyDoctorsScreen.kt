package com.cursokotlin.medialert.features.mydoctors.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.mydoctors.presentation.mappers.DoctorUi
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.MyDoctorsUiState
import com.cursokotlin.medialert.features.mydoctors.presentation.viewmodels.MyDoctorsViewModel
import com.cursokotlin.medialert.features.treatment.presentation.components.LoadingState
import com.cursokotlin.medialert.features.treatment.presentation.components.MessageState
import com.cursokotlin.medialert.features.treatment.presentation.components.OfflineBanner
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientBottomBar
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientSheetScaffold
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.ui.theme.AmberIcon
import com.cursokotlin.medialert.ui.theme.Blue600
import com.cursokotlin.medialert.ui.theme.BlueSoft
import com.cursokotlin.medialert.ui.theme.ErrorRed
import com.cursokotlin.medialert.ui.theme.InkDark
import com.cursokotlin.medialert.ui.theme.InkMuted
import com.cursokotlin.medialert.ui.theme.OutlineGray
import com.cursokotlin.medialert.ui.theme.SuccessGreen

private val RedTile = Color(0xFFFEE2E2)

@Composable
fun MyDoctorsRoute(
    onLinkDoctor: () -> Unit,
    onContact: (String) -> Unit,
    onSessionExpired: () -> Unit,
    onTabClick: (PatientTab) -> Unit,
    viewModel: MyDoctorsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }
    MyDoctorsScreen(state, viewModel::refresh, onLinkDoctor, onContact, onTabClick)
}

@Composable
fun MyDoctorsScreen(
    state: MyDoctorsUiState,
    onRetry: () -> Unit,
    onLinkDoctor: () -> Unit,
    onContact: (String) -> Unit,
    onTabClick: (PatientTab) -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    PatientSheetScaffold(
        chip = "Red médica",
        chipIcon = R.drawable.ic_stethoscope,
        title = "Mis médicos",
        subtitle = when (state.doctors.size) {
            0 -> "Los médicos que dan seguimiento a tus tomas"
            1 -> "1 médico vinculado a tu cuenta"
            else -> "${state.doctors.size} médicos vinculados a tu cuenta"
        },
        snackbar = snackbar,
        bottomBar = { PatientBottomBar(selected = PatientTab.DOCTORS, onTabClick = onTabClick) },
    ) {
        if (state.showBanner) {
            OfflineBanner("No se pudo actualizar", state.errorMessage.orEmpty())
            Spacer(Modifier.height(12.dp))
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.showLoading -> LoadingState("Cargando tus médicos…")
                state.showError -> MessageState(
                    R.drawable.ic_wifi_off, ErrorRed, RedTile, "No pudimos cargar a tus médicos",
                    state.errorMessage.orEmpty(), "Reintentar", onRetry,
                )
                state.showEmpty -> MessageState(
                    R.drawable.ic_stethoscope, Blue600, BlueSoft, "Aún no tienes médicos",
                    "Vincúlate con tu médico para recibir sus recetas y recordatorios.", null, {},
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    items(state.doctors, key = { it.id }) { DoctorCard(it, onContact) }
                }
            }
        }
        Button(
            onClick = onLinkDoctor,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue600),
        ) {
            Icon(painterResource(R.drawable.ic_qr), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Vincular nuevo médico", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DoctorCard(doctor: DoctorUi, onContact: (String) -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, OutlineGray)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            DoctorHeader(doctor)
            Spacer(Modifier.height(12.dp))
            Text("TRATAMIENTOS ACTIVOS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Blue600)
            Spacer(Modifier.height(4.dp))
            if (doctor.treatments.isEmpty()) {
                Text("Sin tratamientos activos por ahora", fontSize = 13.sp, color = InkMuted)
            } else {
                doctor.treatments.forEach { treatment ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            treatment.title,
                            fontSize = 13.sp,
                            color = InkDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            treatment.status,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (treatment.status == "En curso") SuccessGreen else AmberIcon,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(doctor.linkedLabel, fontSize = 12.sp, color = InkMuted)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { onContact(doctor.id) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
            ) { Text("Contactar médico", color = Blue600) }
        }
    }
}

/** Iniciales, nombre y correo del médico. */
@Composable
internal fun DoctorHeader(doctor: DoctorUi) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).clip(CircleShape).background(BlueSoft), contentAlignment = Alignment.Center) {
            Text(doctor.initials, color = Blue600, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(doctor.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark)
            Text(doctor.email, fontSize = 12.sp, color = InkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
