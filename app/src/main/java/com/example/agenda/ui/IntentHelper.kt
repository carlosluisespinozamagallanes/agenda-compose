package com.example.agenda.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.SnackbarHostState
import com.example.agenda.data.local.AppointmentEntity
import java.net.URLEncoder

object IntentHelper {

    fun openWhatsApp(
        context: Context,
        appointment: AppointmentEntity,
        onNotAvailable: () -> Unit
    ) {
        val text = "Hola ${appointment.clientName}, te escribo respecto a tu orden de servicio de " +
            "${appointment.description} programada para ${formatDateTime(appointment.dateTimeMillis)}. " +
            "Quedo atento para confirmar la visita técnica y el cobro. Gracias."
        val encodedPhone = appointment.phone.replace(Regex("[^0-9+]"), "")
        val url = "https://wa.me/$encodedPhone?text=${URLEncoder.encode(text, "UTF-8")}"
        openUrl(context, url, onNotAvailable)
    }

    fun openMaps(
        context: Context,
        address: String,
        onNotAvailable: () -> Unit
    ) {
        val url = "https://www.google.com/maps/search/?api=1&query=${URLEncoder.encode(address, "UTF-8")}"
        openUrl(context, url, onNotAvailable)
    }

    private fun openUrl(context: Context, url: String, onNotAvailable: () -> Unit) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(url)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (context.packageManager.resolveActivity(intent, 0) != null) {
            context.startActivity(intent)
        } else {
            onNotAvailable()
        }
    }
}
