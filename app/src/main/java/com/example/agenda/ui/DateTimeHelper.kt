package com.example.agenda.ui

import java.text.DateFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatDate(millis: Long): String =
    DateFormat.getDateInstance(DateFormat.SHORT, Locale.getDefault()).format(Date(millis))

fun formatTime(millis: Long): String =
    DateFormat.getTimeInstance(DateFormat.SHORT, Locale.getDefault()).format(Date(millis))

fun formatDateTime(millis: Long): String = "${formatDate(millis)} ${formatTime(millis)}"

fun formatCurrency(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.getDefault()).format(amount)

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
