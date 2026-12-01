package com.cursokotlin.medialert

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.cursokotlin.medialert.features.notifications.data.system.PushNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MedialertApp : Application(), Configuration.Provider {

    @Inject lateinit var pushNotifier: PushNotifier

    // Permite que Hilt cree los workers de WorkManager con sus dependencias
    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        // El canal debe existir antes de que llegue el primer aviso
        pushNotifier.createChannel()
    }
}
