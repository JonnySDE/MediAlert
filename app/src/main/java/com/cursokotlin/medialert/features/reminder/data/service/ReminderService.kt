package com.cursokotlin.medialert.features.reminder.data.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.core.common.TimeSource
import com.cursokotlin.medialert.features.reminder.domain.usecases.PlayDoseAlertUseCase
import com.cursokotlin.medialert.features.reminder.presentation.ReminderActivity
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseStatus
import com.cursokotlin.medialert.features.treatment.domain.usecases.ObserveDoseUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/**
 * Servicio en primer plano que hace sonar una toma: notificación con Tomar, Posponer y Omitir,
 * pantalla completa sobre el bloqueo, vibración y linterna. Se detiene en cuanto la toma se responde
 * (desde la notificación, la pantalla de recordatorio o Hoy) o después de unos minutos.
 */
@AndroidEntryPoint
class ReminderService : Service() {

    @Inject lateinit var playDoseAlert: PlayDoseAlertUseCase
    @Inject lateinit var observeDose: ObserveDoseUseCase
    @Inject lateinit var timeSource: TimeSource

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var ringing: Job? = null
    private var currentDoseId: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val doseId = intent?.getStringExtra(EXTRA_DOSE_ID)
        if (intent?.action == ACTION_STOP || doseId == null) {
            stopRinging(keepNotification = false)
            return START_NOT_STICKY
        }
        createChannel(this)
        startInForeground(doseId)
        ring(doseId)
        return START_NOT_STICKY
    }

    private fun startInForeground(doseId: String) {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
        } else {
            0
        }
        ServiceCompat.startForeground(this, notificationId(doseId), buildNotification(this, doseId), type)
    }

    private fun ring(doseId: String) {
        ringing?.cancel()
        currentDoseId = doseId
        ringing = scope.launch {
            // Al cancelar este job se apagan la vibración y la linterna: se libera el hardware
            val alert = launch { withTimeoutOrNull(RING_MS) { playDoseAlert() } }
            launch {
                // En cuanto la toma deja de estar pendiente o se pospone, se detiene la alerta
                val now = timeSource.nowMillis()
                observeDose(doseId).first { dose ->
                    dose == null || dose.status != DoseStatus.PENDING || (dose.postponedUntilMillis ?: 0) > now
                }
                alert.cancel()
                stopRinging(keepNotification = false)
            }
            alert.join()
            // Pasó el tiempo sin respuesta: la notificación se queda para responder después
            stopRinging(keepNotification = true)
        }
    }

    private fun stopRinging(keepNotification: Boolean) {
        ringing?.cancel()
        ringing = null
        ServiceCompat.stopForeground(
            this,
            if (keepNotification) ServiceCompat.STOP_FOREGROUND_DETACH else ServiceCompat.STOP_FOREGROUND_REMOVE,
        )
        if (!keepNotification) currentDoseId?.let { NotificationManagerCompat.from(this).cancel(notificationId(it)) }
        stopSelf()
    }

    // Android 14+: un servicio corto tiene un límite de tiempo; si se alcanza, se detiene la alerta
    override fun onTimeout(startId: Int) {
        stopRinging(keepNotification = true)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_DOSE_ID = "dose_id"
        private const val ACTION_STOP = "medialert.reminder.STOP"
        const val CHANNEL_ID = "recordatorios_tomas"
        private const val RING_MS = 2 * 60_000L

        fun ringIntent(context: Context, doseId: String) =
            Intent(context, ReminderService::class.java).putExtra(EXTRA_DOSE_ID, doseId)

        fun notificationId(doseId: String) = doseId.hashCode()

        fun createChannel(context: Context) {
            val channel = NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName("Recordatorios de tomas")
                .setDescription("Suena a la hora de cada toma para que respondas Tomar, Posponer u Omitir")
                .setVibrationEnabled(false) // La vibración la controla la app con su propio patrón
                .build()
            NotificationManagerCompat.from(context).createNotificationChannel(channel)
        }

        @SuppressLint("MissingPermission")
        private fun buildNotification(context: Context, doseId: String): Notification {
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val screen = PendingIntent.getActivity(context, doseId.hashCode(), ReminderActivity.intent(context, doseId), flags)
            fun action(label: String, action: DoseAction) = NotificationCompat.Action.Builder(
                0, label, ReminderActionReceiver.pendingIntent(context, doseId, action),
            ).build()
            // Por privacidad, la notificación no muestra el nombre del medicamento
            return NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Es hora de tu toma")
                .setContentText("Toca para ver tu medicamento y responder")
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setOngoing(true)
                .setContentIntent(screen)
                .setFullScreenIntent(screen, true)
                .addAction(action("Tomar", DoseAction.TAKE))
                .addAction(action("Posponer 15 min", DoseAction.POSTPONE))
                .addAction(action("Omitir", DoseAction.SKIP))
                .build()
        }
    }
}
