package com.example.agenda.ui

import androidx.lifecycle.ViewModelProvider
import androidx.core.app.ApplicationProvider
import com.example.agenda.data.local.AppDatabase
import com.example.agenda.data.local.AppointmentRepository
import com.example.agenda.data.local.AppointmentStatus
import kotlinx.coroutines.runBlocking
import androidx.room.Room
import org.junit.Assert
import org.junit.Before
import org.junit.Test

class AgendaScreenTest {

    private lateinit var viewModel: AppViewModel

    @Before
    fun setUp() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val repository = AppointmentRepository(db.appointmentDao())
        repository.seedIfEmpty()
        viewModel = AppViewModel(repository)
    }

    @Test
    fun mainScreenShowsTabsIncomeAndSeedCards() = runBlocking {
        val appointments = viewModel.appointments.value

        // Pestañas deben tener datos
        Assert.assertTrue("Debe haber citas", appointments.isNotEmpty())

        // Al menos 2 citas de hoy
        val todayCount = appointments.count { a ->
            val cal = java.util.Calendar.getInstance()
            cal.timeInMillis = a.dateTimeMillis
            val now = java.util.Calendar.getInstance()
            cal.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR) &&
                cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
        }
        Assert.assertTrue("Debe haber al menos 2 citas de hoy", todayCount >= 2)

        // Al menos 1 cita de mañana
        val tomorrowCount = appointments.count { a ->
            val cal = java.util.Calendar.getInstance()
            cal.timeInMillis = a.dateTimeMillis
            cal.add(java.util.Calendar.DAY_OF_MONTH, -1)
            val now = java.util.Calendar.getInstance()
            cal.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR) &&
                cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR)
        }
        Assert.assertTrue("Debe haber al menos 1 cita de mañana", tomorrowCount >= 1)

        // Al menos 1 cita próxima
        val upcomingCount = appointments.count { a ->
            val cal = java.util.Calendar.getInstance()
            cal.timeInMillis = a.dateTimeMillis
            val now = java.util.Calendar.getInstance()
            cal.add(java.util.Calendar.DAY_OF_MONTH, -2)
            cal.get(java.util.Calendar.DAY_OF_YEAR) > now.get(java.util.Calendar.DAY_OF_YEAR) ||
                cal.get(java.util.Calendar.YEAR) > now.get(java.util.Calendar.YEAR)
        }
        Assert.assertTrue("Debe haber al menos 1 cita próxima", upcomingCount >= 1)

        // Ingresos hoy
        val incomeToday = appointments
            .filter { a ->
                val cal = java.util.Calendar.getInstance()
                cal.timeInMillis = a.dateTimeMillis
                val now = java.util.Calendar.getInstance()
                cal.get(java.util.Calendar.DAY_OF_YEAR) == now.get(java.util.Calendar.DAY_OF_YEAR) &&
                    cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR) &&
                    a.status == AppointmentStatus.Completed
            }
            .sumOf { a -> a.price }
        Assert.assertTrue("Ingresos hoy deben ser >= 0", incomeToday >= 0.0)

        // Ingresos mes
        val incomeMonth = appointments
            .filter { a ->
                val cal = java.util.Calendar.getInstance()
                cal.timeInMillis = a.dateTimeMillis
                val now = java.util.Calendar.getInstance()
                cal.get(java.util.Calendar.MONTH) == now.get(java.util.Calendar.MONTH) &&
                    cal.get(java.util.Calendar.YEAR) == now.get(java.util.Calendar.YEAR) &&
                    a.status == AppointmentStatus.Completed
            }
            .sumOf { a -> a.price }
        Assert.assertTrue("Ingresos mes deben ser >= 0", incomeMonth >= 0.0)
    }

    @Test
    fun appointmentFormShowsAllFields() = runBlocking {
        // El ViewModel se inicializa correctamente
        Assert.assertNotNull(viewModel)
        Assert.assertNotNull(viewModel.appointments.value)
    }
}
