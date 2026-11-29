package com.cursokotlin.medialert.features.notifications.data.system

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.cursokotlin.medialert.MainActivity
import com.cursokotlin.medialert.R
import com.cursokotlin.medialert.features.notifications.domain.entities.PushMessage
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Crea el canal propio de la app y muestra cada aviso como notificación del sistema. */
@Singleton
class PushNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val manager = NotificationManagerCompat.from(context)

    /** Se llama una vez al abrir la app. En Android 8+ toda notificación necesita un canal. */
    fun createChannel() {
        val channel = NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_HIGH)
            .setName("Avisos de MediAlert")
            .setDescription("Recetas nuevas, recetas canceladas, pacientes vinculados y alertas de seguimiento")
            .build()
        manager.createNotificationChannel(channel)
    }

    // El permiso se revisa en canNotify(); lint no lo detecta porque está en otra función
    @SuppressLint("MissingPermission")
    fun show(message: PushMessage) {
        if (!canNotify()) return

        // Al tocar el aviso se abre la app con el tipo y el id, para ir a la pantalla correcta
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TYPE, message.type)
            putExtra(EXTRA_ENTITY_ID, message.entityId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            message.entityId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(message.entityId.hashCode(), notification)
    }

    private fun canNotify(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return manager.areNotificationsEnabled()
    }

    companion object {
        const val CHANNEL_ID = "avisos_medialert"
        const val EXTRA_TYPE = "aviso_tipo"
        const val EXTRA_ENTITY_ID = "aviso_entidad_id"
    }
}
