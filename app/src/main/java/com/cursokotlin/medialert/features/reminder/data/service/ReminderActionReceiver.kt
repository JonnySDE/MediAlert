package com.cursokotlin.medialert.features.reminder.data.service

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.cursokotlin.medialert.features.treatment.domain.entities.DoseAction
import com.cursokotlin.medialert.features.treatment.domain.usecases.AnswerDoseUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Recibe Tomar, Posponer u Omitir desde los botones de la notificación, sin abrir la app. */
@AndroidEntryPoint
class ReminderActionReceiver : BroadcastReceiver() {

    @Inject lateinit var answerDose: AnswerDoseUseCase

    override fun onReceive(context: Context, intent: Intent) {
        val doseId = intent.getStringExtra(EXTRA_DOSE_ID) ?: return
        val action = intent.getStringExtra(EXTRA_ACTION)?.let { DoseAction.valueOf(it) } ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Se guarda aunque no haya internet; el servicio deja de sonar al ver la toma respondida
                answerDose(doseId, action)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private const val EXTRA_DOSE_ID = "dose_id"
        private const val EXTRA_ACTION = "action"

        fun pendingIntent(context: Context, doseId: String, action: DoseAction): PendingIntent = PendingIntent.getBroadcast(
            context,
            (doseId + action.name).hashCode(),
            Intent(context, ReminderActionReceiver::class.java).putExtra(EXTRA_DOSE_ID, doseId).putExtra(EXTRA_ACTION, action.name),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
