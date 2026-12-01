package com.cursokotlin.medialert

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.cursokotlin.medialert.features.notifications.data.system.PushNotifier
import com.cursokotlin.medialert.features.reminder.data.alarm.ReminderPlanner
import com.cursokotlin.medialert.features.reminder.data.service.ReminderService
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MedialertApp : Application(), Configuration.Provider {

    @Inject lateinit var pushNotifier: PushNotifier
    @Inject lateinit var reminderPlanner: ReminderPlanner

    // Permite que Hilt cree los workers de WorkManager con sus dependencias
    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // El canal debe existir antes de que llegue el primer aviso
        pushNotifier.createChannel()
        ReminderService.createChannel(this)
        // Programa las alarmas de las tomas y las mantiene al día mientras la app esté viva
        reminderPlanner.start()
    }
}
