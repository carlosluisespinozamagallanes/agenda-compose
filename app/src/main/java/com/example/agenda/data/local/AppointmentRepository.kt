package com.example.agenda.data.local

import kotlinx.coroutines.flow.Flow

class AppointmentRepository(private val dao: AppointmentDao) {

    val appointments: Flow<List<AppointmentEntity>> = dao.getAll()

    fun today(): Flow<List<AppointmentEntity>> = dao.getToday()
    fun tomorrow(): Flow<List<AppointmentEntity>> = dao.getTomorrow()
    fun upcoming(): Flow<List<AppointmentEntity>> = dao.getUpcoming()

    suspend fun count(): Int = dao.count()

    suspend fun save(appointment: AppointmentEntity): Long {
        return if (appointment.id == 0) {
            dao.insert(appointment)
        } else {
            dao.update(appointment)
            appointment.id.toLong()
        }
    }

    suspend fun delete(appointment: AppointmentEntity) = dao.delete(appointment)

    suspend fun seedIfEmpty() {
        if (count() == 0) {
            dao.insertAll(*SeedData.generate(System.currentTimeMillis()).toTypedArray())
        }
    }
}
