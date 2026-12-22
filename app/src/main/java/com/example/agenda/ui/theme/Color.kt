package com.example.agenda.ui.theme

import androidx.compose.ui.graphics.Color

val Background = Color(0xFF0B0B0B)
val Surface = Color(0xFF141414)
val SurfaceVariant = Color(0xFF1E1E1E)
val Primary = Color(0xFFC39AF7)
val OnPrimary = Color(0xFF000000)
val PrimaryContainer = Color(0xFF2E1A47)
val Secondary = Color(0xFF7DD3FC)
val OnSecondary = Color(0xFF000000)
val SecondaryContainer = Color(0xFF11324A)
val Outline = Color(0xFF333333)
val Error = Color(0xFFF48FB1)
val ErrorContainer = Color(0xFF4A1A1A)
val OnSurface = Color(0xFFFFFFFF)
val OnSurfaceVariant = Color(0xFFA8A8A8)
val InverseSurface = Color(0xFFE5E5E5)
val Success = Color(0xFF81C784)
val Warning = Color(0xFFFFD180)

fun statusColor(status: String): Color = when (status) {
    com.example.agenda.data.local.AppointmentStatus.Pending -> Warning
    com.example.agenda.data.local.AppointmentStatus.Completed -> Success
    else -> Error
}
