package com.cursokotlin.medialert.features.reminder.data.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.cursokotlin.medialert.core.hardware.alarm.domain.repositories.AlarmRepository
import com.cursokotlin.medialert.features.reminder.domain.repositories.ReminderScheduler
import com.cursokotlin.medialert.features.reminder.presentation.ReminderActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Programa las tomas con AlarmManager. Usa alarmas exactas si el usuario las permitió en Permisos. */
@Singleton
class AlarmReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val alarms: AlarmRepository,
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(doseId: String, atMillis: Long) {
        val trigger = triggerIntent(doseId, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        if (alarms.canScheduleExactAlarms()) {
            // Alarma de reloj: suena puntual aunque el celular esté en ahorro de energía
            val show = PendingIntent.getActivity(
                context, doseId.hashCode(), ReminderActivity.intent(context, doseId),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(atMillis, show), trigger)
        } else {
            // Sin permiso de alarmas exactas, Android puede retrasarla unos minutos
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, trigger)
        }
    }

    override fun cancel(doseId: String) {
        triggerIntent(doseId, PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    private fun triggerIntent(doseId: String, flag: Int): PendingIntent? = PendingIntent.getBroadcast(
        context,
        doseId.hashCode(),
        Intent(context, DoseAlarmReceiver::class.java).putExtra(DoseAlarmReceiver.EXTRA_DOSE_ID, doseId),
        flag or PendingIntent.FLAG_IMMUTABLE,
    )
}
