package com.cursokotlin.medialert.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.cursokotlin.medialert.features.notifications.presentation.permissions.RequestNotificationPermission
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.features.treatment.presentation.screens.TodayRoute

/**
 * Pantallas del paciente. Viven en su propio archivo para que el médico (DoctorNavGraph)
 * y el paciente no se pisen al editar AppNavHost.
 */
fun NavGraphBuilder.patientGraph(navController: NavHostController) {
    val goToLogin: () -> Unit = {
        navController.navigate(Route.Login) { popUpTo(0) { inclusive = true } }
    }
    val onTabClick: (PatientTab) -> Unit = { tab ->
        // Siguientes commits: Mis recetas, Mis médicos e Historial
        if (tab == PatientTab.TODAY) navController.navigate(Route.PatientHome) { launchSingleTop = true }
    }

    composable<Route.PatientHome> {
        RequestNotificationPermission(
            reason = "Te avisaremos cuando tu médico te envíe o cancele una receta.",
        )
        TodayRoute(onSessionExpired = goToLogin, onTabClick = onTabClick)
    }
}
