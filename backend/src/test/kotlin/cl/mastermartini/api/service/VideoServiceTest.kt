package cl.mastermartini.api.service

import cl.mastermartini.api.dto.VideoRequestDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.DatoInvalidoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Curso
import cl.mastermartini.api.model.CursoVideo
import cl.mastermartini.api.model.TipoContenido
import cl.mastermartini.api.model.Video
import cl.mastermartini.api.repository.CategoriaRepository
import cl.mastermartini.api.repository.CursoVideoRepository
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

        val resultado = VideoService(repo, mockk(), mockk()).listar(null, null)

        resultado shouldHaveSize 1
        resultado[0].titulo shouldBe "Leche Asada"
        resultado[0].tipo shouldBe TipoContenido.RECETA
    }

    "un filtro con solo espacios se trata como si no hubiera filtro" {
        val repo = mockk<VideoRepository>()
        every { repo.buscar(any(), any()) } returns emptyList()

        VideoService(repo, mockk(), mockk()).listar("   ", "")

        verify { repo.buscar(null, null) }
    }

    "buscarPorId lanza NoEncontradoException si el video no existe" {
        val repo = mockk<VideoRepository>()
        every { repo.findById("v99") } returns Optional.empty()

        shouldThrow<NoEncontradoException> {
            VideoService(repo, mockk(), mockk()).buscarPorId("v99")
        }
    }

    val pedido = VideoRequestDTO(
        titulo = "Helado", descripcion = null, duracion = "1:00", categoria = "Gelatería",
        producto = "Martini Gelato", youtubeVideoId = "-tH8LKMzGN0", tipo = TipoContenido.RECETA
    )

    "crear un video con una categoría que no existe lanza DatoInvalidoException" {
        val repo = mockk<VideoRepository>()
        val categorias = mockk<CategoriaRepository>()
        every { repo.findAll() } returns emptyList()
        every { categorias.existsByNombre("Inventada") } returns false

        val error = shouldThrow<DatoInvalidoException> {
            VideoService(repo, mockk(), categorias).crear(pedido.copy(categoria = "Inventada"))
        }
        error.message shouldBe "La categoría 'Inventada' no existe"
        verify(exactly = 0) { repo.save(any()) }
    }

    "crear un video que dura 0:00 lanza DatoInvalidoException" {
        val repo = mockk<VideoRepository>()
        val categorias = mockk<CategoriaRepository>()
        every { repo.findAll() } returns emptyList()
        every { categorias.existsByNombre("Gelatería") } returns true

        shouldThrow<DatoInvalidoException> {
            VideoService(repo, mockk(), categorias).crear(pedido.copy(duracion = "0:00"))
        }
        verify(exactly = 0) { repo.save(any()) }
    }

    "buscar % no trae todos los videos: se busca como letra" {
        val repo = mockk<VideoRepository>()
        every { repo.buscar(null, "!%") } returns emptyList()

        VideoService(repo, mockk(), mockk()).listar(null, "%")

        verify(exactly = 1) { repo.buscar(null, "!%") }
    }

    "no se puede borrar el único video de un curso, el curso quedaría vacío" {
        val repo = mockk<VideoRepository>()
        val cursoVideos = mockk<CursoVideoRepository>()
        val curso = Curso(id = "c7", titulo = "Heladería artesanal")
        every { repo.findById("v01") } returns Optional.of(videoPrueba)
        every { cursoVideos.findByVideo_Id("v01") } returns listOf(CursoVideo(curso = curso, video = videoPrueba, orden = 1))
        every { cursoVideos.countByCurso_Id("c7") } returns 1

        val error = shouldThrow<ConflictoException> { VideoService(repo, cursoVideos, mockk()).eliminar("v01") }
        error.message shouldBe "Es el único video del curso 'Heladería artesanal'. Edita o borra el curso primero"
        verify(exactly = 0) { cursoVideos.deleteByVideo_Id(any()) }
        verify(exactly = 0) { repo.delete(any()) }
    }

    "un video que está en un curso con más videos sí se puede borrar" {
        val repo = mockk<VideoRepository>(relaxed = true)
        val cursoVideos = mockk<CursoVideoRepository>(relaxed = true)
        val curso = Curso(id = "c1", titulo = "Pastelería y cremas")
        every { repo.findById("v01") } returns Optional.of(videoPrueba)
        every { cursoVideos.findByVideo_Id("v01") } returns listOf(CursoVideo(curso = curso, video = videoPrueba, orden = 1))
        every { cursoVideos.countByCurso_Id("c1") } returns 5
        every { cursoVideos.findByCurso_IdOrderByOrdenAsc("c1") } returns emptyList()

        VideoService(repo, cursoVideos, mockk()).eliminar("v01")

        verify(exactly = 1) { cursoVideos.deleteByVideo_Id("v01") }
        verify(exactly = 1) { repo.delete(videoPrueba) }
    }
})
