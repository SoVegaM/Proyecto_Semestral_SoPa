package com.example.app_gruposopa

import com.example.app_gruposopa.data.remote.ApiService
import com.example.app_gruposopa.data.remote.dto.EventoDTO
import com.example.app_gruposopa.data.repository.EventosRepository
import com.example.app_gruposopa.domain.model.Evento
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class EventosRepositoryTest : StringSpec({

    "obtenerEventos() debe retornar la lista de eventos transformada desde la API" {
        val fakeEventosDTO = listOf(
            EventoDTO(
                id = "ev1",
                titulo = "Taller de Chocolatería",
                detalle = "Sábado 10:00 hrs",
                fecha = "2026-12-15",
                cupos = 20,
                cuposDisponibles = 15
            ),
            EventoDTO(
                id = "ev2",
                titulo = "Pastelería Moderna",
                detalle = "Domingo 15:00 hrs",
                fecha = "2026-12-20",
                cupos = 15,
                cuposDisponibles = 8
            )
        )

        val esperados = listOf(
            Evento(id = "ev1", titulo = "Taller de Chocolatería", detalle = "Sábado 10:00 hrs", cuposDisponibles = 15),
            Evento(id = "ev2", titulo = "Pastelería Moderna", detalle = "Domingo 15:00 hrs", cuposDisponibles = 8)
        )

        val mockApi = mockk<ApiService>()
        coEvery { mockApi.obtenerEventos() } returns fakeEventosDTO

        val repo = EventosRepository(api = mockApi)

        runTest {
            val resultado = repo.obtenerEventos()
            resultado shouldContainExactly esperados
        }
    }
})