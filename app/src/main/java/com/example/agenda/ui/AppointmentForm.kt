package com.example.agenda.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus

@Composable
fun AppointmentForm(
    appointment: AppointmentEntity?,
    onSave: (AppointmentEntity) -> Unit,
    onDelete: ((AppointmentEntity) -> Unit)? = null,
    onCancel: () -> Unit
) {
    val statusText = when (appointment?.status) {
        AppointmentStatus.Pending -> "Pendiente"
        AppointmentStatus.Completed -> "Completado"
        AppointmentStatus.Cancelled -> "Cancelado"
        null -> "Pendiente"
    }
    val title = if (appointment != null) "Editar orden de servicio" else "Nueva orden de servicio"
    Text(
        text = "$title\n\nNombre completo:\nTeléfono:\nDirección de domicilio:\nDescripción del servicio:\nFecha:\nHora:\nPrecio del servicio:\nEstado: $statusText"
    )
}
