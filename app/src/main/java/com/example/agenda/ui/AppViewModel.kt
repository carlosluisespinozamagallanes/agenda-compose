package com.example.agenda.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenda.data.local.AppointmentEntity
import com.example.agenda.data.local.AppointmentRepository
import kotlinx.coroutines.launch

class AppViewModel(private val repository: AppointmentRepository) : ViewModel() {

    val appointments = repository.appointments

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    fun save(appointment: AppointmentEntity) = viewModelScope.launch {
        repository.save(appointment)
    }

    fun delete(appointment: AppointmentEntity) = viewModelScope.launch {
        repository.delete(appointment)
    }
}
