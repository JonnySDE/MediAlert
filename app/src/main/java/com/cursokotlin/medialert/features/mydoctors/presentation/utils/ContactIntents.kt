package com.cursokotlin.medialert.features.mydoctors.presentation.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.cursokotlin.medialert.features.mydoctors.domain.policies.PhoneNumber

/** Abren otra aplicación con los datos del médico. Devuelven false si el celular no tiene ninguna. */
fun Context.openEmail(email: String): Boolean =
    open(Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null)))

/** Abre el marcador con el número escrito; el paciente decide si llama, así no hace falta permiso. */
fun Context.openDialer(phone: String): Boolean =
    open(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)))

/** Si WhatsApp no está instalado, el enlace se abre en el navegador. */
fun Context.openWhatsApp(phone: String): Boolean =
    open(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/${PhoneNumber.forWhatsApp(phone)}")))

private fun Context.open(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
}
