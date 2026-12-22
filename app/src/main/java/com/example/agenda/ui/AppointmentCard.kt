package com.example.agenda.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageVector
import androidx.compose.ui.text.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus
import com.example.agenda.ui.theme.Primary
import com.example.agenda.ui.theme.SurfaceVariant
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
    val color = statusColor(appointment.status)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onEdit() }
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
            elevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = appointment.clientName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    StatusChip(status = appointment.status, color = color)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = appointment.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text =
                            "${formatDate(appointment.dateTimeMillis)}  ${formatTime(appointment.dateTimeMillis)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachMoney,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatCurrency(appointment.price),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionIcon(
                        imageVector = Icons.Default.Message,
                        tint = Primary,
                        label = "WhatsApp",
                        onClick = onWhatsApp
                    )
                    QuickActionIcon(
                        imageVector = Icons.Default.Map,
                        tint = Primary,
                        label = "Mapas",
                        onClick = onMaps
                    )
                    QuickActionIcon(
                        imageVector =
                            if (appointment.status == AppointmentStatus.Completed)
                                Icons.Default.CheckCircle
                            else Icons.Default.CheckCircleOutline,
                        tint = color,
                        label =
                            if (appointment.status == AppointmentStatus.Completed) "Reabrir"
                            else "Completar",
                        onClick = onToggleComplete
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionIcon(
    imageVector: ImageVector,
    tint: Color,
    label: String,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(imageVector = imageVector, contentDescription = label, tint = tint)
    }
}

@Composable
private fun StatusChip(status: String, color: Color) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .background(color = color, shape = RoundedCornerShape(8.dp))
    ) {
        Text(
            text = status.first().uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF0B0B0B),
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
