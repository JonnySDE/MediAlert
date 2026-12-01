package com.cursokotlin.medialert.features.reminder.data.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.cursokotlin.medialert.features.reminder.data.service.ReminderService

/** Android lo llama a la hora de la toma: arranca el servicio que hace sonar el recordatorio. */
class DoseAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val doseId = intent.getStringExtra(EXTRA_DOSE_ID) ?: return
        // Una alarma exacta permite iniciar un servicio en primer plano aunque la app esté cerrada
        ContextCompat.startForegroundService(context, ReminderService.ringIntent(context, doseId))
    }

    companion object {
        const val EXTRA_DOSE_ID = "dose_id"
    }
}
