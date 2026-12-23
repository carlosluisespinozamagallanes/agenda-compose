package com.example.agenda.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.BoundsInRoot
import androidx.compose.ui.test.ComposeTestRule
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.createComposeRule
import androidx.compose.ui.test.displayDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.contains
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntilIdle
import androidx.test.core.app.ApplicationProvider
import com.example.agenda.data.local.AppDatabase
import com.example.agenda.data.local.AppointmentRepository
import com.example.agenda.ui.theme.AgendaTheme
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.room.Room

@OptIn(ExperimentalComposeUiApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class AgendaScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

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
    fun mainScreenShowsTabsIncomeAndSeedCards() = runTest {
        composeTestRule.setContent {
            AgendaTheme {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(412.dp, 915.dp)
                ) {
                    AgendaScreen(viewModel)
                }
            }
        }
        composeTestRule.waitUntilIdle()

        // Título y pestañas
        composeTestRule.onNodeWithText("Órdenes de Servicio").assertIsDisplayed()
        composeTestRule.onNode(hasText(contains("Hoy"))).assertIsDisplayed()
        composeTestRule.onNode(hasText(contains("Mañana"))).assertIsDisplayed()
        composeTestRule.onNode(hasText(contains("Próximos"))).assertIsDisplayed()

        // Resumen de ingresos
        composeTestRule.onNodeWithText("Ingresos hoy").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ingresos mes").assertIsDisplayed()

        // Al menos 2 tarjetas semilla de hoy
        composeTestRule.onNodeWithText("María López").assertIsDisplayed()
        composeTestRule.onNodeWithText("Carlos Méndez").assertIsDisplayed()

        // Botones de acción rápida y FAB dentro del ancho 412dp y sin solaparse
        checkActionButtonsWithinWidthAndNoOverlap(composeTestRule)
    }

    @Test
    fun appointmentFormShowsAllFields() = runTest {
        composeTestRule.setContent {
            AgendaTheme {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.size(412.dp, 915.dp)
                ) {
                    AgendaScreen(viewModel)
                }
            }
        }
        composeTestRule.waitUntilIdle()

        // Abrir el formulario de nueva orden de servicio
        composeTestRule.onNode(hasContentDescription("Nueva orden")).performClick()
        composeTestRule.waitUntilIdle()

        // Todos los campos del formulario deben estar visibles
        composeTestRule.onNodeWithText("Nombre completo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Teléfono").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dirección de domicilio").assertIsDisplayed()
        composeTestRule.onNodeWithText("Descripción del servicio").assertIsDisplayed()
        composeTestRule.onNode(hasText(contains("Fecha:"))).assertIsDisplayed()
        composeTestRule.onNode(hasText(contains("Hora:"))).assertIsDisplayed()
        composeTestRule.onNodeWithText("Precio del servicio").assertIsDisplayed()
        composeTestRule.onNodeWithText("Estado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pendiente").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completado").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancelado").assertIsDisplayed()
    }

    private fun checkActionButtonsWithinWidthAndNoOverlap(rule: ComposeTestRule) {
        val descriptions = listOf("WhatsApp", "Mapas", "Completar", "Reabrir", "Nueva orden")
        val bounds = mutableListOf<BoundsInRoot>()
        for (description in descriptions) {
            val collection = rule.onAllNodes(hasContentDescription(description))
            for (i in 0 until collection.size) {
                bounds.add(collection[i].getUnclippedBoundsInRoot())
            }
        }
        val widthPx = 412.dp.toPx(rule.displayDensity)
        for (b in bounds) {
            Assert.assertTrue(
                "Botón se sale del ancho 412dp: right=${b.right} widthPx=$widthPx"
            ) { b.right <= widthPx + 1 }
        }
        for (i in bounds.indices) {
            for (j in i + 1 until bounds.size) {
                val a = bounds[i]
                val b = bounds[j]
                Assert.assertFalse("Botones solapados: $a vs $b") { overlaps(a, b) }
            }
        }
    }

    private fun overlaps(a: BoundsInRoot, b: BoundsInRoot): Boolean =
        a.left < b.right && a.right > b.left && a.top < b.bottom && a.bottom > b.top
}
