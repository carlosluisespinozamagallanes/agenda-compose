package com.example.agenda.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus

@Composable
fun AppointmentForm(
    appointment: AppointmentEntity?,
    onSave: (AppointmentEntity) -> Unit,
    onCancel: () -> Unit
) {
    val isEditing = appointment != null
    val title = if (isEditing) "Editar orden de servicio" else "Nueva orden de servicio"

    // Se reinicializa al cambiar la cita que se edita.
    val idKey = appointment?.id
    var clientName by remember(idKey) { mutableStateOf(appointment?.clientName ?: "") }
    var phone by remember(idKey) { mutableStateOf(appointment?.phone ?: "") }
    var address by remember(idKey) { mutableStateOf(appointment?.address ?: "") }
    var description by remember(idKey) { mutableStateOf(appointment?.description ?: "") }
    var dateText by remember(idKey) {
        mutableStateOf(formatDate(appointment?.dateTimeMillis ?: System.currentTimeMillis()))
    }
    var timeText by remember(idKey) {
        mutableStateOf(formatTime(appointment?.dateTimeMillis ?: System.currentTimeMillis()))
    }
    var priceText by remember(idKey) {
        mutableStateOf(
            if (appointment != null && appointment.price > 0) appointment.price.toString() else ""
        )
    }
    var status by remember(idKey) {
        mutableStateOf(appointment?.status ?: AppointmentStatus.Pending)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        TextField(
            label = { Text(text = "Nombre completo") },
            value = clientName,
            onValueChange = { clientName = it }
        )
        Spacer(Modifier.height(12.dp))
        TextField(
            label = { Text(text = "Teléfono") },
            value = phone,
            onValueChange = { phone = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(12.dp))
        TextField(
            label = { Text(text = "Dirección de domicilio") },
            value = address,
            onValueChange = { address = it }
        )
        Spacer(Modifier.height(12.dp))
        TextField(
            label = { Text(text = "Descripción del servicio") },
            value = description,
            onValueChange = { description = it }
        )
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextField(
                label = { Text(text = "Fecha") },
                value = dateText,
                onValueChange = { dateText = it },
                modifier = Modifier.weight(1f)
            )
            TextField(
                label = { Text(text = "Hora") },
                value = timeText,
                onValueChange = { timeText = it },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Time)
            )
        }
        Spacer(Modifier.height(12.dp))
        TextField(
            label = { Text(text = "Precio del servicio") },
            value = priceText,
            onValueChange = { priceText = it },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(12.dp))

        Text(
            text = "Estado",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                AppointmentStatus.Pending,
                AppointmentStatus.Completed,
                AppointmentStatus.Cancelled
            ).forEach { state ->
                Button(
                    onClick = { status = state },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (status == state) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
                ) {
                    Text(text = state)
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text(text = "Cancelar")
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                try {
                    val dateTime = parseDateTime(dateText, timeText)
                    val price = priceText.toDoubleOrNull() ?: 0.0
                    val entity = AppointmentEntity(
                        id = appointment?.id ?: 0,
                        clientName = clientName.trim(),
                        phone = phone.trim(),
                        address = address.trim(),
                        description = description.trim(),
                        dateTimeMillis = dateTime,
                        price = price,
                        status = status
                    )
                    onSave(entity)
                } catch (e: Exception) {
                    // Entrada inválida: no guardar
                }
            }) {
                Text(text = "Guardar")
            }
        }
    }
}
