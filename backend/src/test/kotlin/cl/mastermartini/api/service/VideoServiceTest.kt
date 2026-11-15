package cl.mastermartini.api.service

import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.TipoContenido
import cl.mastermartini.api.model.Video
import cl.mastermartini.api.repository.VideoRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.util.Optional

class VideoServiceTest : StringSpec({

    val videoPrueba = Video(
        id = "v01",
        titulo = "Leche Asada",
        descripcion = "Video con Bravo Crem Azucarada",
        duracion = "1:16",
        categoria = "Cremas Vegetales UHT",
        producto = "Bravo Crem Azucarada",
        youtubeVideoId = "-tH8LKMzGN0",
        tipo = TipoContenido.RECETA
    )

    "listar devuelve los videos convertidos a DTO" {
        val repo = mockk<VideoRepository>()
        every { repo.buscar(null, null) } returns listOf(videoPrueba)

        val resultado = VideoService(repo, mockk()).listar(null, null)

        resultado shouldHaveSize 1
        resultado[0].titulo shouldBe "Leche Asada"
        resultado[0].tipo shouldBe TipoContenido.RECETA
    }

    "un filtro con solo espacios se trata como si no hubiera filtro" {
        val repo = mockk<VideoRepository>()
        every { repo.buscar(any(), any()) } returns emptyList()

        VideoService(repo, mockk()).listar("   ", "")

        verify { repo.buscar(null, null) }
    }

    "buscarPorId lanza NoEncontradoException si el video no existe" {
        val repo = mockk<VideoRepository>()
        every { repo.findById("v99") } returns Optional.empty()

        shouldThrow<NoEncontradoException> {
            VideoService(repo, mockk()).buscarPorId("v99")
        }
    }
})
