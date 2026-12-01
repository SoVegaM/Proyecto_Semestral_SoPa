package com.example.app_gruposopa

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.domain.model.Evento
import com.example.app_gruposopa.ui.screens.EventosScreen
import com.example.app_gruposopa.ui.viewmodels.EventosViewModel
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class EventosScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun los_eventos_deben_aparecer_en_pantalla() {
        val fakeEventos = listOf(
            Evento(
                id = "1",
                titulo = "Masterclass Panadería",
                detalle = "15 de Mayo - Online",
                cuposDisponibles = 10
            ),
            Evento(
                id = "2",
                titulo = "Decoración con Crema",
                detalle = "20 de Mayo - Santiago",
                cuposDisponibles = 5
            )
        )

        val fakeViewModel = mockk<EventosViewModel>(relaxed = true)
        every { fakeViewModel.estado } returns MutableStateFlow(EstadoCarga.Listo)
        every { fakeViewModel.eventos } returns MutableStateFlow(fakeEventos)
        every { fakeViewModel.inscritos } returns MutableStateFlow(emptySet())
        every { fakeViewModel.procesando } returns MutableStateFlow(null)
        every { fakeViewModel.mensaje } returns MutableStateFlow(null)

        composeRule.setContent {
            EventosScreen(viewModel = fakeViewModel)
        }

        composeRule.onNodeWithText("Masterclass Panadería").assertIsDisplayed()
        composeRule.onNodeWithText("Quedan 10 cupos").assertIsDisplayed()
        composeRule.onNodeWithText("Decoración con Crema").assertIsDisplayed()
    }
}