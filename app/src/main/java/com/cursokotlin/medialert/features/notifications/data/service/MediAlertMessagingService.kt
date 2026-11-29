package com.cursokotlin.medialert.features.notifications.data.service

import com.cursokotlin.medialert.core.session.SessionStorage
import com.cursokotlin.medialert.features.notifications.data.datasources.firebase.toPushMessage
import com.cursokotlin.medialert.features.notifications.data.system.PushNotifier
import com.cursokotlin.medialert.features.notifications.domain.usecases.RegisterDeviceUseCase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Android lo despierta cuando llega un aviso de Firebase, aunque la app esté cerrada. */
@AndroidEntryPoint
class MediAlertMessagingService : FirebaseMessagingService() {

    @Inject lateinit var notifier: PushNotifier
    @Inject lateinit var registerDevice: RegisterDeviceUseCase
    @Inject lateinit var sessionStorage: SessionStorage

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(message: RemoteMessage) {
        val push = message.data.toPushMessage() ?: return
        notifier.show(push)
    }

    /** Firebase puede cambiar el token; si hay sesión, se avisa a la API para no perder avisos. */
    override fun onNewToken(token: String) {
        scope.launch {
            if (sessionStorage.getToken() != null) registerDevice()
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
