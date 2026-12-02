package com.cursokotlin.medialert.features.permissions.presentation.utils

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/** Ficha de la app en Ajustes, para activar permisos que Android ya no deja pedir. */
fun Context.openAppSettings() = launchSettings(appDetailsIntent())

fun Context.openNotificationSettings() = launchSettings(
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
)

fun Context.openExactAlarmSettings() {
    // Antes de Android 12 el permiso se concede solo
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    launchSettings(
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.fromParts("package", packageName, null)),
    )
}

fun Context.openBatterySettings() = launchSettings(
    intent = Intent(
        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
        Uri.fromParts("package", packageName, null),
    ),
    fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS),
)

// Algunos fabricantes no incluyen todas las pantallas: si falla, se abre la ficha de la app
private fun Context.launchSettings(intent: Intent, fallback: Intent? = null) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        try {
            startActivity(fallback ?: appDetailsIntent())
        } catch (e: ActivityNotFoundException) {
            try {
                startActivity(appDetailsIntent())
            } catch (e: ActivityNotFoundException) {
                // No hay ninguna pantalla de ajustes disponible
            }
        }
    }
}

private fun Context.appDetailsIntent() = Intent(
    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
    Uri.fromParts("package", packageName, null),
)