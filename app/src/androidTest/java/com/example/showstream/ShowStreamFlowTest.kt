package com.example.showstream

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.showstream.data.local.SessionManager
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ShowStreamFlowTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        //Sin sesión guardada, la app siempre arraca con el login
        val context = ApplicationProvider.getApplicationContext<Context>()
        SessionManager(context).clear()
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun tearDown() {
        scenario.close()
    }

    /** Espera (hasta 15s) a que haya al menos un elemento con ese texto. */
    private fun ComposeTestRule.esperarTexto(texto: String) {
        waitUntil(timeoutMillis = 15_000) {
            onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty()
        }
    }

    /** Pasa el Splash, rellena el login con el usuario de prueba y entra. */
    private fun iniciarSesion() {
        composeRule.esperarTexto("Email")
        composeRule.onNodeWithText("Email").performTextInput("admin@lasalle.es")
        composeRule.onNodeWithText("Contraseña").performTextInput("admin1234")
        composeRule.onNodeWithText("Iniciar sesión").performClick()
    }

    /** Espera a que la lista cargue (los pósters llevan descripción "Póster de la serie...") */
    private fun esperarLista() {
        // 1º: el login ha funcionado y estamos en la pantalla de series
        composeRule.esperarTexto("Cerrar sesión")
        // 2º: hay al menos una tarjeta de serie en la lista
        composeRule.waitUntil(timeoutMillis = 20_000) {
            composeRule.onAllNodesWithTag("show_item").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun loginValido_muestraLaListaDeSeries() {
        iniciarSesion()
        esperarLista()

        composeRule.onNodeWithText("Cerrar sesión").assertIsDisplayed()
    }

    @Test
    fun tocarUnaSerie_abreElDetalle() {
        iniciarSesion()
        esperarLista()

        composeRule.onAllNodesWithTag("show_item")[0].performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule
                .onAllNodesWithContentDescription("Volver a la lista")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Volver a la lista").assertIsDisplayed()
    }
}