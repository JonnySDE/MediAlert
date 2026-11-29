package com.cursokotlin.medialert

import android.app.Application
import com.cursokotlin.medialert.features.notifications.data.system.PushNotifier
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MedialertApp : Application() {

    @Inject lateinit var pushNotifier: PushNotifier

    override fun onCreate() {
        super.onCreate()
        // El canal debe existir antes de que llegue el primer aviso
        pushNotifier.createChannel()
    }
}
