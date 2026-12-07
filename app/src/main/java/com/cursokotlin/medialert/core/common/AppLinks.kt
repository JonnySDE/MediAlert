package com.cursokotlin.medialert.core.common

import androidx.compose.ui.platform.UriHandler

/** Enlaces externos de la app, en un solo lugar para que el médico y el paciente usen el mismo. */
object AppLinks {
    /** Página informativa de MediAlert: qué es el proyecto y quién lo hizo. */
    const val LANDING = "https://landing-medialert.vercel.app/"
}

/** Abre la página de MediAlert en el navegador. Si el celular no tiene navegador, no hace nada. */
fun UriHandler.openLanding() {
    try {
        openUri(AppLinks.LANDING)
    } catch (e: IllegalArgumentException) {
        // Sin una app que abra enlaces: no hay nada que mostrar
    } catch (e: android.content.ActivityNotFoundException) {
        // Igual que arriba, en versiones de Compose que no envuelven el error
    }
}
