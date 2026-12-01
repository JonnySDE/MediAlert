package com.cursokotlin.medialert.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.cursokotlin.medialert.features.notifications.presentation.permissions.RequestNotificationPermission
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.features.treatment.presentation.screens.PrescriptionsRoute
import com.cursokotlin.medialert.features.treatment.presentation.screens.StartTreatmentRoute
import com.cursokotlin.medialert.features.treatment.presentation.screens.TodayRoute
import kotlinx.serialization.Serializable

/** Rutas propias del paciente. Están aquí para no editar Routes.kt al mismo tiempo que el médico. */
sealed interface PatientRoute {
    @Serializable data object Prescriptions : PatientRoute
    @Serializable data class StartTreatment(val prescriptionId: String) : PatientRoute
}

/**
 * Pantallas del paciente. Viven en su propio archivo para que el médico (DoctorNavGraph)
 * y el paciente no se pisen al editar AppNavHost.
 */
fun NavGraphBuilder.patientGraph(navController: NavHostController) {
    val goToLogin: () -> Unit = {
        navController.navigate(Route.Login) { popUpTo(0) { inclusive = true } }
    }
    // Las pestañas no se apilan: siempre se regresa a Hoy con Atrás
    val onTabClick: (PatientTab) -> Unit = { tab ->
        when (tab) {
            PatientTab.TODAY -> navController.popBackStack(Route.PatientHome, inclusive = false)
            PatientTab.PRESCRIPTIONS -> navController.navigate(PatientRoute.Prescriptions) {
                popUpTo(Route.PatientHome)
                launchSingleTop = true
            }
            // Siguientes commits: Mis médicos e Historial
            PatientTab.DOCTORS, PatientTab.HISTORY -> Unit
        }
    }

    composable<Route.PatientHome> {
        RequestNotificationPermission(
            reason = "Te avisaremos cuando tu médico te envíe o cancele una receta.",
        )
        TodayRoute(onSessionExpired = goToLogin, onTabClick = onTabClick)
    }
    composable<PatientRoute.Prescriptions> {
        PrescriptionsRoute(
            onStartTreatment = { id -> navController.navigate(PatientRoute.StartTreatment(id)) },
            onSessionExpired = goToLogin,
            onTabClick = onTabClick,
        )
    }
    composable<PatientRoute.StartTreatment> {
        StartTreatmentRoute(
            onBack = { navController.popBackStack() },
            // Al iniciar, el paciente regresa a Hoy para ver su primera toma
            onStarted = { navController.popBackStack(Route.PatientHome, inclusive = false) },
            onSessionExpired = goToLogin,
        )
    }
}
