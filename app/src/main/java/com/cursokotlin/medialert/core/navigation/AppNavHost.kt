package com.cursokotlin.medialert.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cursokotlin.medialert.features.auth.domain.entities.Role
import com.cursokotlin.medialert.features.auth.presentation.screens.LoginRoute
import com.cursokotlin.medialert.features.auth.presentation.screens.RegisterRoute
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.StartDestination
import com.cursokotlin.medialert.features.auth.presentation.viewmodels.StartDestinationViewModel
import com.cursokotlin.medialert.features.doctor.presentation.screens.CreatePrescriptionRoute
import com.cursokotlin.medialert.features.doctor.presentation.screens.DoctorAlertsRoute
import com.cursokotlin.medialert.features.doctor.presentation.screens.DoctorHomeRoute
import com.cursokotlin.medialert.features.doctor.presentation.screens.DoctorProfileRoute
import com.cursokotlin.medialert.features.doctor.presentation.screens.LinkPatientRoute
import com.cursokotlin.medialert.features.doctor.presentation.screens.PatientDetailRoute
import com.cursokotlin.medialert.features.doctor.presentation.screens.PrescriptionDetailRoute
import com.cursokotlin.medialert.features.notifications.presentation.permissions.RequestNotificationPermission
import com.cursokotlin.medialert.features.permissions.presentation.screens.PermissionsRoute
import com.cursokotlin.medialert.ui.theme.NavyDark

@Composable
fun AppNavHost(startViewModel: StartDestinationViewModel = hiltViewModel()) {
    val start by startViewModel.start.collectAsStateWithLifecycle()
    when (start) {
        // Mientras se lee la sesión guardada se muestra solo el fondo azul
        null -> Box(Modifier.fillMaxSize().background(NavyDark))
        StartDestination.PATIENT -> AppNavGraph(Route.PatientHome)
        StartDestination.DOCTOR -> AppNavGraph(Route.DoctorHome)
        StartDestination.LOGIN -> AppNavGraph(Route.Login)
    }
}

/** Si ya había una sesión guardada, la app abre directo en la pantalla del paciente o del médico. */
@Composable
private fun AppNavGraph(startDestination: Route) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable<Route.Login> {
            LoginRoute(
                onNavigateToRegister = { navController.navigate(Route.Register) },
                onLoggedIn = { role ->
                    val destination: Route =
                        if (role == Role.DOCTOR) Route.DoctorHome else Route.PatientHome
                    // Login sale del back stack: Atrás no regresa al formulario.
                    navController.navigate(destination) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
            )
        }
        composable<Route.Register> {
            RegisterRoute(
                onBack = { navController.popBackStack() },
                onNavigateToLogin = { navController.popBackStack() },
                onRegistered = {
                    navController.navigate(Route.Permissions) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                },
            )
        }
        composable<Route.Permissions> {
            PermissionsRoute(
                onContinue = {
                    navController.navigate(Route.PatientHome) {
                        popUpTo(Route.Permissions) { inclusive = true }
                    }
                },
            )
        }
        patientGraph(navController)
        composable<Route.DoctorHome> {
            RequestNotificationPermission(
                reason = "Te avisaremos cuando un paciente se vincule contigo o pierda varias tomas seguidas.",
            )
            DoctorHomeRoute(
                onNavigateToLinkPatient = { navController.navigate(Route.LinkPatient) },
                onPatientClick = { patientId ->
                    navController.navigate(Route.PatientDetail(patientId))
                },
                onSessionExpired = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToAlerts = {
                    navController.navigate(Route.DoctorAlerts) {
                        launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(Route.DoctorProfile) {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<Route.LinkPatient> {
            LinkPatientRoute(
                onBack = { navController.popBackStack() },
                onSessionExpired = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable<Route.PatientDetail> {
            PatientDetailRoute(
                onBack = { navController.popBackStack() },
                onViewPrescription = { prescriptionId ->
                    navController.navigate(Route.PrescriptionDetail(prescriptionId))
                },
                onCreatePrescription = { patientId, patientName ->
                    navController.navigate(Route.CreatePrescription(patientId, patientName))
                },
                onSessionExpired = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable<Route.PrescriptionDetail> {
            PrescriptionDetailRoute(
                onBack = { navController.popBackStack() },
                onSessionExpired = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable<Route.CreatePrescription> {
            CreatePrescriptionRoute(
                onBack = { navController.popBackStack() },
                onPrescriptionCreated = { navController.popBackStack() },
                onSessionExpired = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable<Route.DoctorAlerts> {
            DoctorAlertsRoute(
                onNavigatePatients = {
                    navController.navigate(Route.DoctorHome) {
                        popUpTo(Route.DoctorHome) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateProfile = {
                    navController.navigate(Route.DoctorProfile) {
                        launchSingleTop = true
                    }
                },
                onOpenPatient = { patientId ->
                    navController.navigate(Route.PatientDetail(patientId))
                },
                onSessionExpired = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable<Route.DoctorProfile> {
            DoctorProfileRoute(
                onNavigatePatients = {
                    navController.navigate(Route.DoctorHome) {
                        popUpTo(Route.DoctorHome) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onNavigateAlerts = {
                    navController.navigate(Route.DoctorAlerts) {
                        launchSingleTop = true
                    }
                },
                onLoggedOut = {
                    navController.navigate(Route.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
    }
}

@Composable
private fun Placeholder(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(text) }
}