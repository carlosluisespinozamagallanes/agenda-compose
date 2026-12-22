package com.example.agenda.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val phone: String,
    val address: String,
    val description: String,
    val dateTimeMillis: Long,
    val price: Double,
    val status: String = AppointmentStatus.Pending
)

object AppointmentStatus {
    const val Pending = "Pendiente"
    const val Completed = "Completado"
    const val Cancelled = "Cancelado"
}
