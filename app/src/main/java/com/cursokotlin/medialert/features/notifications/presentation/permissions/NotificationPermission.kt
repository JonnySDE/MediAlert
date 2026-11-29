package com.cursokotlin.medialert.features.notifications.presentation.permissions

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Pide el permiso de notificaciones en contexto (Android 13+): primero explica para qué sirve
 * y solo si el usuario acepta se muestra el diálogo del sistema.
 */
@Composable
fun RequestNotificationPermission(reason: String) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val alreadyGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
    ) == PackageManager.PERMISSION_GRANTED

    // rememberSaveable: si el usuario dice "Ahora no", no se vuelve a preguntar al girar la pantalla
    var showRationale by rememberSaveable { mutableStateOf(!alreadyGranted) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    if (!showRationale) return

    AlertDialog(
        onDismissRequest = { showRationale = false },
        title = { Text("Activa los avisos") },
        text = { Text(reason) },
        confirmButton = {
            TextButton(onClick = {
                showRationale = false
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }) { Text("Activar") }
        },
        dismissButton = {
            TextButton(onClick = { showRationale = false }) { Text("Ahora no") }
        },
    )
}
