package com.example.agenda.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardType
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus
import com.example.agenda.ui.theme.Error
import com.example.agenda.ui.theme.OnPrimary
import com.example.agenda.ui.theme.Primary
import com.example.agenda.ui.theme.SurfaceVariant
import java.util.Calendar

@Composable
fun AppointmentForm(
    appointment: AppointmentEntity?,
    onSave: (AppointmentEntity) -> Unit,
    onDelete: ((AppointmentEntity) -> Unit)? = null,
    onCancel: () -> Unit
) {
    val context: Context = LocalContext.current
    val isEditing = appointment != null
    val entityId = appointment?.id ?: 0

    var clientName by remember(appointment) { mutableStateOf(appointment?.clientName ?: "") }
    var phone by remember(appointment) { mutableStateOf(appointment?.phone ?: "") }
    var address by remember(appointment) { mutableStateOf(appointment?.address ?: "") }
    var description by remember(appointment) { mutableStateOf(appointment?.description ?: "") }
    var priceText by remember(appointment) { mutableStateOf(appointment?.price?.toString() ?: "") }
    var dateTimeMillis by remember(appointment) { mutableStateOf(appointment?.dateTimeMillis ?: System.currentTimeMillis()) }
    var status by remember(appointment) { mutableStateOf(appointment?.status ?: AppointmentStatus.Pending) }
    var clientError by remember { mutableStateOf(false) }
    var priceError by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val initialCalendar = Calendar.getInstance().apply { timeInMillis = dateTimeMillis }

    val datePickerDialog = remember(dateTimeMillis) {
        val calendar = Calendar.getInstance().apply { timeInMillis = dateTimeMillis }
        DatePickerDialog(
            context,
            DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
                val selected = Calendar.getInstance().apply { set(year, month, dayOfMonth) }
                val current = Calendar.getInstance().apply { timeInMillis = dateTimeMillis }
                current.set(Calendar.YEAR, selected.get(Calendar.YEAR))
                current.set(Calendar.MONTH, selected.get(Calendar.MONTH))
                current.set(Calendar.DAY_OF_MONTH, selected.get(Calendar.DAY_OF_MONTH))
                dateTimeMillis = current.timeInMillis
                showDatePicker = false
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val timePickerDialog = remember(dateTimeMillis) {
        val calendar = Calendar.getInstance().apply { timeInMillis = dateTimeMillis }
        TimePickerDialog(
            context,
            TimePickerDialog.OnTimeSetListener { _, hourOfDay, minute ->
                val current = Calendar.getInstance().apply { timeInMillis = dateTimeMillis }
                current.set(Calendar.HOUR_OF_DAY, hourOfDay)
                current.set(Calendar.MINUTE, minute)
                current.set(Calendar.SECOND, 0)
                current.set(Calendar.MILLISECOND, 0)
                dateTimeMillis = current.timeInMillis
                showTimePicker = false
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        )
    }

    LaunchedEffect(showDatePicker) {
        if (showDatePicker) datePickerDialog.show()
    }
    LaunchedEffect(showTimePicker) {
        if (showTimePicker) timePickerDialog.show()
    }

    val priceValue = priceText.toDoubleOrNull()
    val formValid = clientName.isNotBlank() && priceValue != null && !clientError && !priceError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = if (isEditing) "Editar orden de servicio" else "Nueva orden de servicio",
            style = MaterialTheme.typography.headlineSmall
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Datos del cliente",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = clientName,
            onValueChange = { clientName = it; clientError = false },
            label = { Text("Nombre completo") },
            placeholder = { Text("Juan Pérez") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            singleLine = true,
            isError = clientError,
            modifier = Modifier.fillMaxWidth()
        )
        if (clientError) {
            Text(text = "El nombre es obligatorio", style = MaterialTheme.typography.labelSmall, color = Error)
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Teléfono") },
            placeholder = { Text("5551 2345") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Dirección de domicilio") },
            placeholder = { Text("Avenida Las Américas 123") },
            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Descripción del servicio") },
            placeholder = { Text("Limpieza profunda de cocina y baños") },
            leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Fecha: ${formatDate(dateTimeMillis)}")
                }
            }
            Button(
                onClick = { showTimePicker = true },
                modifier = Modifier.weight(1f)
            ) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AccessTime, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Hora: ${formatTime(dateTimeMillis)}")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = priceText,
            onValueChange = { priceText = it; priceError = false },
            label = { Text("Precio del servicio") },
            placeholder = { Text("350.00") },
            leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            isError = priceError,
            supportingText = if (priceError) { Text("Ingresa un precio válido") } else null,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Estado",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { status = AppointmentStatus.Pending },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (status == AppointmentStatus.Pending) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (status == AppointmentStatus.Pending) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(text = "Pendiente")
            }
            Button(
                onClick = { status = AppointmentStatus.Completed },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (status == AppointmentStatus.Completed) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (status == AppointmentStatus.Completed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(text = "Completado")
            }
            Button(
                onClick = { status = AppointmentStatus.Cancelled },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (status == AppointmentStatus.Cancelled) Primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (status == AppointmentStatus.Cancelled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Text(text = "Cancelado")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(onClick = onCancel) {
                Text(text = "Cancelar")
            }
            if (isEditing && onDelete != null) {
                val appt = appointment
                Button(
                    onClick = { onDelete(appt) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Error,
                        contentColor = Color(0xFF0B0B0B)
                    )
                ) {
                    Text(text = "Eliminar")
                }
            }
            Button(
                onClick = {
                    clientError = clientName.isBlank()
                    priceError = priceText.isBlank() || priceText.toDoubleOrNull() == null
                    if (!clientError && !priceError) {
                        val entity = AppointmentEntity(
                            id = entityId,
                            clientName = clientName.trim(),
                            phone = phone.trim(),
                            address = address.trim(),
                            description = description.trim(),
                            dateTimeMillis = dateTimeMillis,
                            price = priceText.toDoubleOrNull() ?: 0.0,
                            status = status
                        )
                        onSave(entity)
                    }
                },
                enabled = formValid
            ) {
                Text(text = if (isEditing) "Guardar cambios" else "Guardar orden")
            }
        }
    }
}
