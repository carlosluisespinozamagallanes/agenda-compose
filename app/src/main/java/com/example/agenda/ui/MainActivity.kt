package com.example.agenda.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agenda.data.local.AppDatabase
import com.example.agenda.data.local.AppointmentRepository
import com.example.agenda.ui.theme.AgendaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val context = applicationContext
        setContent {
            val databaseState = remember { mutableStateOf<AppDatabase?>(null) }

            // Inicialización segura de Room en Dispatchers.IO con try/catch.
            LaunchedEffect(Unit) {
                databaseState.value = withContext(Dispatchers.IO) {
                    try {
                        AppDatabase.getDatabase(context)
                    } catch (e: Exception) {
                        null
                    }
                }
            }

            if (databaseState.value == null) {
                AgendaTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Text(
                            text = "Cargando Órdenes de Servicio…",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            } else {
                val repository = AppointmentRepository(databaseState.value!!.appointmentDao())
                val viewModel: AppViewModel = viewModel { AppViewModel(repository) }
                AgendaTheme {
                    AgendaScreen(viewModel)
                }
            }
        }
    }
}
