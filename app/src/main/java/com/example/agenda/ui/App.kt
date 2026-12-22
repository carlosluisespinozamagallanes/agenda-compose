package com.example.agenda.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agenda.data.local.AppDatabase
import com.example.agenda.data.local.AppointmentRepository
import com.example.agenda.ui.theme.AgendaTheme

class App : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AppointmentRepository(database.appointmentDao())
        setContent {
            AgendaTheme {
                val viewModel: AppViewModel = viewModel { AppViewModel(repository) }
                AgendaScreen(viewModel)
            }
        }
    }
}
