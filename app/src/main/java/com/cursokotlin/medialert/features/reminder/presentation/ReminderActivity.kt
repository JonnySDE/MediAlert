package com.cursokotlin.medialert.features.reminder.presentation

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cursokotlin.medialert.ui.theme.MediAlertTheme
import dagger.hilt.android.AndroidEntryPoint

/** Pantalla completa del recordatorio. Se muestra encima de la pantalla de bloqueo. */
@AndroidEntryPoint
class ReminderActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()
        enableEdgeToEdge()
        setContent {
            MediAlertTheme {
                ReminderRoute(onClose = { finish() })
            }
        }
    }

    // Si llega otro recordatorio mientras está abierta, se muestra el nuevo
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        finish()
        startActivity(intent)
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }
    }

    companion object {
        const val EXTRA_DOSE_ID = "doseId"

        fun intent(context: Context, doseId: String): Intent =
            Intent(context, ReminderActivity::class.java)
                .putExtra(EXTRA_DOSE_ID, doseId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    }
}
