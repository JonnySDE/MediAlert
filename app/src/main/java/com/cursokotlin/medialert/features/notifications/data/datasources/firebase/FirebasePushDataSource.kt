package com.cursokotlin.medialert.features.notifications.data.datasources.firebase

import com.google.firebase.installations.FirebaseInstallations
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Único lugar de la app que habla con Firebase para obtener los identificadores del celular. */
@Singleton
class FirebasePushDataSource @Inject constructor() {

    /** Token con el que Firebase entrega los avisos a este celular. Puede cambiar con el tiempo. */
    suspend fun token(): String = FirebaseMessaging.getInstance().token.await()

    /** Identificador fijo de esta instalación de la app. La API lo usa como id del dispositivo. */
    suspend fun installationId(): String = FirebaseInstallations.getInstance().id.await()
}
