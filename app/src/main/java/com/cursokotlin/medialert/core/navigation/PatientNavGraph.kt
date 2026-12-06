package com.cursokotlin.medialert.core.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.cursokotlin.medialert.features.mydoctors.presentation.screens.ContactDoctorRoute
import com.cursokotlin.medialert.features.mydoctors.presentation.screens.LinkDoctorRoute
import com.cursokotlin.medialert.features.mydoctors.presentation.screens.MyDoctorsRoute
import com.cursokotlin.medialert.features.mydoctors.presentation.screens.ScanQrRoute
import com.cursokotlin.medialert.features.permissions.presentation.screens.PermissionsRoute
import com.cursokotlin.medialert.features.profile.presentation.screens.PatientProfileRoute
import com.cursokotlin.medialert.features.notifications.presentation.permissions.RequestNotificationPermission
import com.cursokotlin.medialert.features.treatment.presentation.components.PatientTab
import com.cursokotlin.medialert.features.treatment.presentation.screens.HistoryRoute
import com.cursokotlin.medialert.features.treatment.presentation.screens.PrescriptionsRoute
import com.cursokotlin.medialert.features.treatment.presentation.screens.StartTreatmentRoute
import com.cursokotlin.medialert.features.treatment.presentation.screens.TodayRoute
import kotlinx.serialization.Serializable

/** Rutas propias del paciente. Están aquí para no editar Routes.kt al mismo tiempo que el médico. */
sealed interface PatientRoute {
    @Serializable data object Prescriptions : PatientRoute
    @Serializable data class StartTreatment(val prescriptionId: String) : PatientRoute
    @Serializable data object MyDoctors : PatientRoute
    @Serializable data object LinkDoctor : PatientRoute
    @Serializable data object ScanQr : PatientRoute
    @Serializable data class ContactDoctor(val doctorId: String) : PatientRoute
    @Serializable data object History : PatientRoute
    @Serializable data object Profile : PatientRoute
    @Serializable data object PhonePermissions : PatientRoute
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
            PatientTab.DOCTORS -> navController.navigate(PatientRoute.MyDoctors) {
                popUpTo(Route.PatientHome)
                launchSingleTop = true
            }
            PatientTab.HISTORY -> navController.navigate(PatientRoute.History) {
                popUpTo(Route.PatientHome)
                launchSingleTop = true
            }
        }
    }
    val openProfile: () -> Unit = { navController.navigate(PatientRoute.Profile) { launchSingleTop = true } }

    composable<Route.PatientHome> {
        RequestNotificationPermission(
            reason = "Te avisaremos cuando tu médico te envíe o cancele una receta.",
        )
        TodayRoute(onSessionExpired = goToLogin, onTabClick = onTabClick, onProfile = openProfile)
    }
    composable<PatientRoute.Prescriptions> {
        PrescriptionsRoute(
            onStartTreatment = { id -> navController.navigate(PatientRoute.StartTreatment(id)) },
            onSessionExpired = goToLogin,
            onTabClick = onTabClick,
            onProfile = openProfile,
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
    composable<PatientRoute.MyDoctors> {
        MyDoctorsRoute(
            onLinkDoctor = { navController.navigate(PatientRoute.LinkDoctor) },
            onContact = { id -> navController.navigate(PatientRoute.ContactDoctor(id)) },
            onSessionExpired = goToLogin,
            onTabClick = onTabClick,
            onProfile = openProfile,
        )
    }
    composable<PatientRoute.LinkDoctor> {
        LinkDoctorRoute(
            onBack = { navController.popBackStack() },
            onOpenCamera = { navController.navigate(PatientRoute.ScanQr) { launchSingleTop = true } },
            onLinked = { navController.popBackStack(PatientRoute.MyDoctors, inclusive = false) },
            onSessionExpired = goToLogin,
        )
    }
    composable<PatientRoute.ScanQr> {
        ScanQrRoute(
            // Atrás y "Escribir código" regresan a la pantalla donde se escribe
            onBack = { navController.popBackStack(PatientRoute.LinkDoctor, inclusive = false) },
            onLinked = { navController.popBackStack(PatientRoute.MyDoctors, inclusive = false) },
            onSessionExpired = goToLogin,
        )
    }
    composable<PatientRoute.ContactDoctor> {
        ContactDoctorRoute(onBack = { navController.popBackStack() }, onSessionExpired = goToLogin)
    }
    composable<PatientRoute.History> {
        HistoryRoute(onSessionExpired = goToLogin, onTabClick = onTabClick, onProfile = openProfile)
    }
    composable<PatientRoute.Profile> {
        PatientProfileRoute(
            onBack = { navController.popBackStack() },
            onMyDoctors = { onTabClick(PatientTab.DOCTORS) },
            onPermissions = { navController.navigate(PatientRoute.PhonePermissions) { launchSingleTop = true } },
            onLoggedOut = goToLogin,
        )
    }
    // La misma pantalla de permisos del registro; desde Mi perfil, continuar solo regresa
    composable<PatientRoute.PhonePermissions> {
        PermissionsRoute(onContinue = { navController.popBackStack() })
    }
}
