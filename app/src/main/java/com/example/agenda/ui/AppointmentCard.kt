package com.example.agenda.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus
import com.example.agenda.ui.theme.statusColor

@Composable
fun AppointmentCard(
    appointment: AppointmentEntity,
    onEdit: () -> Unit,
    onWhatsApp: () -> Unit,
    onMaps: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val statusText = when (appointment.status) {
        AppointmentStatus.Pending -> "Pendiente"
        AppointmentStatus.Completed -> "Completado"
        AppointmentStatus.Cancelled -> "Cancelado"
        else -> "Desconocido"
    }
    Text(
        text = "${appointment.clientName}\n${appointment.description}\n${formatDate(appointment.dateTimeMillis)} ${formatTime(appointment.dateTimeMillis)}\n${formatCurrency(appointment.price)}\nEstado: $statusText",
        style = MaterialTheme.typography.titleMedium
    )
}
