package com.example.agenda.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus
import com.example.agenda.ui.theme.statusColor

@Composable
fun AppointmentCard(
    context: Context,
    appointment: AppointmentEntity,
    onEdit: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val statusText = when (appointment.status) {
        AppointmentStatus.Pending -> "Pendiente"
        AppointmentStatus.Completed -> "Completado"
        AppointmentStatus.Cancelled -> "Cancelado"
        else -> "Desconocido"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = appointment.clientName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = appointment.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${formatDate(appointment.dateTimeMillis)} ${formatTime(appointment.dateTimeMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Estado: $statusText",
                    style = MaterialTheme.typography.bodySmall,
                    color = statusColor(appointment.status)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { IntentHelper.openWhatsApp(context, appointment) { /* n/a */ } }) {
                    Text(text = "WhatsApp")
                }
                Button(onClick = { IntentHelper.openMaps(context, appointment.address) { /* n/a */ } }) {
                    Text(text = "Ver en mapas")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { onEdit() }) {
                    Text(text = "Editar")
                }
                Button(onClick = { onToggleComplete() }) {
                    Text(text = "Cambiar estado")
                }
                Button(onClick = { onDelete() }) {
                    Text(text = "Eliminar")
                }
            }
        }
    }
}
