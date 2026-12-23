package com.example.agenda.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus
import com.example.agenda.ui.theme.statusColor
import java.util.Calendar

@Composable
fun AgendaScreen(viewModel: AppViewModel) {
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<AppointmentEntity?>(null) }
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

    val todayCards = appointments.filter { isSameDay(it.dateTimeMillis, todayStart) }
    val tomorrowCards = appointments.filter { isSameDay(it.dateTimeMillis, tomorrowStart) }
    val upcomingCards = appointments.filter { it.dateTimeMillis > tomorrowStart }

    val incomeToday = appointments
        .filter { a -> isSameDay(a.dateTimeMillis, todayStart) && a.status == AppointmentStatus.Completed }
        .sumOf { a -> a.price }
    val incomeMonth = appointments
        .filter { a -> isSameMonth(a.dateTimeMillis) && a.status == AppointmentStatus.Completed }
        .sumOf { a -> a.price }

    BoxContent(
        viewModel = viewModel,
        showForm = showForm,
        editing = editing,
        onNew = { editing = null; showForm = true },
        onEdit = { a -> editing = a; showForm = true },
        onSave = { entity ->
            viewModel.save(entity)
            editing = null
            showForm = false
        },
        onCancel = { editing = null; showForm = false },
        onWhatsApp = { a -> openWhatsApp(a) },
        onMaps = { address -> openMaps(address) },
        onToggle = { a -> toggleStatus(viewModel, a) },
        onDelete = { a -> viewModel.delete(a) },
        todayCards = todayCards,
        tomorrowCards = tomorrowCards,
        upcomingCards = upcomingCards,
        incomeToday = incomeToday,
        incomeMonth = incomeMonth
    )
}

@Composable
private fun BoxContent(
    viewModel: AppViewModel,
    showForm: Boolean,
    editing: AppointmentEntity?,
    onNew: () -> Unit,
    onEdit: (AppointmentEntity) -> Unit,
    onSave: (AppointmentEntity) -> Unit,
    onCancel: () -> Unit,
    onWhatsApp: (AppointmentEntity) -> Unit,
    onMaps: (String) -> Unit,
    onToggle: (AppointmentEntity) -> Unit,
    onDelete: (AppointmentEntity) -> Unit,
    todayCards: List<AppointmentEntity>,
    tomorrowCards: List<AppointmentEntity>,
    upcomingCards: List<AppointmentEntity>,
    incomeToday: Double,
    incomeMonth: Double
) {
    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Órdenes de Servicio") },
                    colors = TopAppBarDefaults.mediumTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = onNew) {
                    Text(text = "Nueva orden")
                }
            },
            content = { padding ->
                LazyColumn(modifier = Modifier.padding(padding)) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Órdenes de Servicio",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Ingresos hoy: ${formatCurrency(incomeToday)}   Ingresos mes: ${formatCurrency(incomeMonth)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    item {
                        sectionTitle("Hoy (${todayCards.size})")
                    }
                    items(todayCards, key = { it.id }) { a ->
                        AppointmentCard(
                            appointment = a,
                            onEdit = { onEdit(a) },
                            onWhatsApp = { onWhatsApp(a) },
                            onMaps = { onMaps(a.address) },
                            onToggleComplete = { onToggle(a) },
                            onDelete = { onDelete(a) }
                        )
                    }
                    item {
                        sectionTitle("Mañana (${tomorrowCards.size})")
                    }
                    items(tomorrowCards, key = { it.id }) { a ->
                        AppointmentCard(
                            appointment = a,
                            onEdit = { onEdit(a) },
                            onWhatsApp = { onWhatsApp(a) },
                            onMaps = { onMaps(a.address) },
                            onToggleComplete = { onToggle(a) },
                            onDelete = { onDelete(a) }
                        )
                    }
                    item {
                        sectionTitle("Próximos (${upcomingCards.size})")
                    }
                    items(upcomingCards, key = { it.id }) { a ->
                        AppointmentCard(
                            appointment = a,
                            onEdit = { onEdit(a) },
                            onWhatsApp = { onWhatsApp(a) },
                            onMaps = { onMaps(a.address) },
                            onToggleComplete = { onToggle(a) },
                            onDelete = { onDelete(a) }
                        )
                    }
                }
            }
        )

        if (showForm) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
            ) {
                AppointmentForm(
                    appointment = editing,
                    onSave = onSave,
                    onCancel = onCancel
                )
            }
        }
    }
}

@Composable
private fun sectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}

private fun toggleStatus(viewModel: AppViewModel, appointment: AppointmentEntity) {
    val next = when (appointment.status) {
        AppointmentStatus.Pending -> AppointmentStatus.Completed
        AppointmentStatus.Completed -> AppointmentStatus.Cancelled
        AppointmentStatus.Cancelled -> AppointmentStatus.Pending
        else -> AppointmentStatus.Pending
    }
    viewModel.save(appointment.copy(status = next))
}

private fun openWhatsApp(appointment: AppointmentEntity) {
    val context = androidx.compose.ui.platform.LocalContext.current
    IntentHelper.openWhatsApp(context, appointment) { /* WhatsApp no disponible */ }
}

private fun openMaps(address: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    IntentHelper.openMaps(context, address) { /* Mapas no disponible */ }
}
