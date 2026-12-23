package com.example.agenda.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentStatus
import com.example.agenda.ui.theme.statusColor

@Composable
fun AgendaScreen(viewModel: AppViewModel) {
    var appointments by remember { mutableStateOf(emptyList<AppointmentEntity>()) }
    androidx.compose.runtime.LaunchedEffect(viewModel) {
        viewModel.appointments.collect { appointments = it }
    }

    val referenceMillis = androidx.compose.runtime.remember { java.lang.System.currentTimeMillis() }
    val todayStart = startOfDay(referenceMillis)
    val tomorrowCalendar = java.util.Calendar.getInstance().apply {
        timeInMillis = referenceMillis
        add(java.util.Calendar.DAY_OF_MONTH, 1)
    }
    val tomorrowStart = startOfDay(tomorrowCalendar.timeInMillis)

    val countToday = appointments.count { a -> isSameDay(a.dateTimeMillis, todayStart) }
    val countTomorrow = appointments.count { a -> isSameDay(a.dateTimeMillis, tomorrowStart) }
    val countUpcoming = appointments.count { a -> a.dateTimeMillis > tomorrowStart }

    val incomeToday = appointments
        .filter { a -> isSameDay(a.dateTimeMillis, todayStart) && a.status == AppointmentStatus.Completed }
        .sumOf { a -> a.price }
    val incomeMonth = appointments
        .filter { a -> isSameMonth(a.dateTimeMillis) && a.status == AppointmentStatus.Completed }
        .sumOf { a -> a.price }

    val todayCards = appointments.filter { a -> isSameDay(a.dateTimeMillis, todayStart) }
    val tomorrowCards = appointments.filter { a -> isSameDay(a.dateTimeMillis, tomorrowStart) }
    val upcomingCards = appointments.filter { a -> a.dateTimeMillis > tomorrowStart }

    val sb = StringBuilder()
    sb.append("Órdenes de Servicio\n")
    sb.append("\n")
    sb.append("Ingresos hoy: ${formatCurrency(incomeToday)}\n")
    sb.append("Ingresos mes: ${formatCurrency(incomeMonth)}\n")
    sb.append("\n")
    sb.append("Hoy ($countToday):\n")
    todayCards.forEach { a ->
        sb.append("  ${a.clientName}: ${a.description} - ${formatCurrency(a.price)}\n")
    }
    sb.append("\nMañana ($countTomorrow):\n")
    tomorrowCards.forEach { a ->
        sb.append("  ${a.clientName}: ${a.description} - ${formatCurrency(a.price)}\n")
    }
    sb.append("\nPróximos ($countUpcoming):\n")
    upcomingCards.forEach { a ->
        sb.append("  ${a.clientName}: ${a.description} - ${formatCurrency(a.price)}\n")
    }

    Text(
        text = sb.toString()
    )
}
