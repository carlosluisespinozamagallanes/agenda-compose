package com.example.agenda.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))

fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(millis))

fun formatDateTime(millis: Long): String = "${formatDate(millis)} ${formatTime(millis)}"

fun parseDateTime(date: String, time: String): Long {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.parse("$date $time")?.time ?: System.currentTimeMillis()
}

fun formatCurrency(amount: Double): String =
    java.text.NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount)

fun startOfDay(millis: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = millis
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

fun isSameDay(a: Long, b: Long): Boolean = startOfDay(a) == startOfDay(b)

fun isSameMonth(millis: Long): Boolean {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance()
    target.timeInMillis = millis
    return target.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
        target.get(Calendar.MONTH) == now.get(Calendar.MONTH)
}
