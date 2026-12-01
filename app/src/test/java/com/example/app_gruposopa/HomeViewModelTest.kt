package com.example.app_gruposopa

import com.example.app_gruposopa.data.repository.ContenidosRepository
import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.domain.model.TipoContenido
import com.example.app_gruposopa.ui.viewmodels.HomeViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest : StringSpec({

    val testDispatcher = UnconfinedTestDispatcher()

    beforeTest {
        Dispatchers.setMain(testDispatcher)
    }

    afterTest {
        Dispatchers.resetMain()
    }

    "contenidosFiltrados debe filtrar correctamente por categoría seleccionada" {
        val fakeVideos = listOf(
            ContenidoMasterMartini(
                id = "1",
                titulo = "Ganache de Chocolate",
                descripcion = "Video con Caravella",
                duracion = "05:30",
                categoria = "Chocolatería",
                producto = "Caravella",
                youtubeVideoId = "abc123",
                tipo = TipoContenido.RECETA
            ),
            ContenidoMasterMartini(
                id = "2",
                titulo = "Montado de Crema",
                descripcion = "Video con Decor Up",
                duracion = "03:15",
                categoria = "Pastelería",
                producto = "Decor Up",
                youtubeVideoId = "def456",
                tipo = TipoContenido.TECNICA
            )
        )

        val mockRepo = mockk<ContenidosRepository>(relaxed = true)
        every { mockRepo.videos } returns MutableStateFlow(fakeVideos)
        every { mockRepo.estadoCatalogo } returns MutableStateFlow(EstadoCarga.Listo)
        every { mockRepo.categorias } returns MutableStateFlow(listOf("Chocolatería", "Pastelería"))
        every { mockRepo.cursos } returns MutableStateFlow(emptyList())
        every { mockRepo.ultimoVisto } returns MutableStateFlow(null)
        every { mockRepo.obtenerVideos() } returns fakeVideos

        val viewModel = HomeViewModel(repository = mockRepo)

        runTest {
            viewModel.seleccionarCategoria("Chocolatería")
            val filtrados = viewModel.contenidosFiltrados.first { it.size == 1 }
            filtrados shouldContainExactly listOf(fakeVideos[0])
        }
    }
})