package com.example.agenda.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabDefaults
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus
import com.example.agenda.ui.theme.Primary
import com.example.agenda.ui.theme.SurfaceVariant
import com.example.agenda.ui.theme.statusColor
import java.util.Calendar

enum class AppointmentTab { Today, Tomorrow, Upcoming }

sealed class FormMode {
    object Add : FormMode()
    data class Edit(val id: Int) : FormMode()
}

@Composable
fun AgendaScreen(viewModel: AppViewModel) {
    var tab by remember { mutableStateOf(AppointmentTab.Today) }
    var formMode by remember { mutableStateOf<FormMode?>(null) }
    var deleteTarget by remember { mutableStateOf<AppointmentEntity?>(null) }
    var transientMessage by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(transientMessage) {
        transientMessage?.let { snackbarHostState.showSnackbar(it) }
        transientMessage = null
    }

    var appointments by remember { mutableStateOf(emptyList<AppointmentEntity>()) }
    LaunchedEffect(viewModel) {
        viewModel.appointments.collect { appointments = it }
    }

    val referenceMillis = remember { System.currentTimeMillis() }
    val todayStart = startOfDay(referenceMillis)
    val tomorrowCalendar = Calendar.getInstance().apply {
        timeInMillis = referenceMillis
        add(Calendar.DAY_OF_MONTH, 1)
    }
    val tomorrowStart = startOfDay(tomorrowCalendar.timeInMillis)

    val countToday = appointments.count { isSameDay(it.dateTimeMillis, todayStart) }
    val countTomorrow = appointments.count { isSameDay(it.dateTimeMillis, tomorrowStart) }
    val countUpcoming = appointments.count { it.dateTimeMillis > tomorrowStart }

    val filtered = when (tab) {
        AppointmentTab.Today -> appointments.filter { isSameDay(it.dateTimeMillis, todayStart) }
        AppointmentTab.Tomorrow -> appointments.filter { isSameDay(it.dateTimeMillis, tomorrowStart) }
        AppointmentTab.Upcoming -> appointments.filter { it.dateTimeMillis > tomorrowStart }
    }

    val incomeToday = appointments
        .filter { isSameDay(it.dateTimeMillis, todayStart) && it.status == AppointmentStatus.Completed }
        .sumOf { it.price }
    val incomeMonth = appointments
        .filter { isSameMonth(it.dateTimeMillis) && it.status == AppointmentStatus.Completed }
        .sumOf { it.price }

    val editMode = formMode as? FormMode.Edit
    val editAppointment = if (editMode != null) {
        appointments.find { it.id == editMode.id }
    } else null

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = if (formMode == null) {
            FloatingActionButton(
                onClick = { formMode = FormMode.Add },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva orden")
            }
        } else null
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Text(
                text = "Órdenes de Servicio",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            HeaderSummary(incomeToday = incomeToday, incomeMonth = incomeMonth)

            Spacer(modifier = Modifier.height(16.dp))

            TabRow(
                selectedTabIndex = tab.ordinal,
                onTabClick = { index -> tab = AppointmentTab.values()[index] },
                indicator = {
                    TabDefaults.Indicator(
                        modifier = Modifier.width(64.dp),
                        indicatorShape = RoundedCornerShape(8.dp)
                    )
                },
                containerColor = SurfaceVariant
            ) {
                Tab(
                    selected = tab == AppointmentTab.Today,
                    onClick = { tab = AppointmentTab.Today }
                ) {
                    Text(text = "Hoy ($countToday)")
                }
                Tab(
                    selected = tab == AppointmentTab.Tomorrow,
                    onClick = { tab = AppointmentTab.Tomorrow }
                ) {
                    Text(text = "Mañana ($countTomorrow)")
                }
                Tab(
                    selected = tab == AppointmentTab.Upcoming,
                    onClick = { tab = AppointmentTab.Upcoming }
                ) {
                    Text(text = "Próximos ($countUpcoming)")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (formMode == null) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp)
                ) {
                    items(
                        items = filtered,
                        key = { it.id.toString() }
                    ) { appointment ->
                        AppointmentCard(
                            appointment = appointment,
                            onEdit = { formMode = FormMode.Edit(appointment.id) },
                            onWhatsApp = {
                                IntentHelper.openWhatsApp(
                                    LocalContext.current,
                                    appointment,
                                    { transientMessage = "No se pudo abrir WhatsApp" }
                                )
                            },
                            onMaps = {
                                IntentHelper.openMaps(
                                    LocalContext.current,
                                    appointment.address,
                                    { transientMessage = "No se pudo abrir Mapas" }
                                )
                            },
                            onToggleComplete = {
                                val next = if (appointment.status == AppointmentStatus.Completed) {
                                    AppointmentStatus.Pending
                                } else {
                                    AppointmentStatus.Completed
                                }
                                viewModel.save(appointment.copy(status = next))
                                transientMessage = "Estado actualizado"
                            },
                            onDelete = { deleteTarget = appointment }
                        )
                    }
                }
                if (filtered.isEmpty()) {
                    EmptyListMessage(tab = tab)
                }
            }

            if (formMode != null) {
                AppointmentForm(
                    appointment = editAppointment,
                    onSave = { entity ->
                        viewModel.save(entity)
                        formMode = null
                        transientMessage = "Orden guardada"
                    },
                    onDelete = { entity ->
                        viewModel.delete(entity)
                        formMode = null
                        transientMessage = "Orden eliminada"
                    },
                    onCancel = { formMode = null }
                )
            }

            deleteTarget?.let { appointment ->
                ConfirmDeleteDialog(
                    appointment = appointment,
                    onConfirm = {
                        viewModel.delete(appointment)
                        deleteTarget = null
                        transientMessage = "Orden eliminada"
                    },
                    onCancel = { deleteTarget = null }
                )
            }
        }
    }
}

@Composable
private fun HeaderSummary(incomeToday: Double, incomeMonth: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IncomeChip(label = "Ingresos hoy", amount = incomeToday)
        IncomeChip(label = "Ingresos mes", amount = incomeMonth)
    }
}

@Composable
private fun IncomeChip(label: String, amount: Double) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatCurrency(amount),
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
private fun EmptyListMessage(tab: AppointmentTab) {
    val label = when (tab) {
        AppointmentTab.Today -> "para hoy"
        AppointmentTab.Tomorrow -> "para mañana"
        AppointmentTab.Upcoming -> "próximas"
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Event,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No hay órdenes $label",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ConfirmDeleteDialog(
    appointment: AppointmentEntity,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("Eliminar orden") },
        text = {
            Text("¿Eliminar la orden de ${appointment.clientName}? Esta acción no se puede deshacer.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Eliminar",
                    style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFF48FB1))
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(text = "Cancelar")
            }
        }
    )
}
