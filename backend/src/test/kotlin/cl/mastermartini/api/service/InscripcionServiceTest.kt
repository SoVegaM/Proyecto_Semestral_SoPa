package cl.mastermartini.api.service

import cl.mastermartini.api.dto.InscripcionRequestDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Evento
import cl.mastermartini.api.model.Inscripcion
import cl.mastermartini.api.model.Usuario
import cl.mastermartini.api.repository.EventoRepository
import cl.mastermartini.api.repository.InscripcionRepository
import cl.mastermartini.api.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.time.LocalDate
import java.util.Optional

class InscripcionServiceTest : StringSpec({

    val usuario = Usuario(id = 1, nombre = "Ana", correo = "ana@correo.cl", clave = "123456")
    val evento = Evento(
        id = "taller_templado",
        titulo = "Taller de templado de chocolate",
        detalle = "15 dic - Presencial - Centro Técnico",
        fecha = LocalDate.of(2026, 12, 15),
        cupos = 20
    )

    // Arma el servicio con los tres repositorios simulados
    fun crearServicio(
        yaInscrito: Boolean = false,
        inscritos: Long = 0
    ): Pair<InscripcionService, InscripcionRepository> {
        val inscripciones = mockk<InscripcionRepository>()
        val usuarios = mockk<UsuarioRepository>()
        val eventos = mockk<EventoRepository>()
        every { usuarios.findById(1) } returns Optional.of(usuario)
        every { eventos.findById("taller_templado") } returns Optional.of(evento)
        every { inscripciones.existsByUsuario_IdAndEvento_Id(1, "taller_templado") } returns yaInscrito
        every { inscripciones.countByEvento_Id("taller_templado") } returns inscritos
        every { inscripciones.save(any()) } answers { firstArg<Inscripcion>().apply { id = 10 } }
        return InscripcionService(inscripciones, usuarios, eventos) to inscripciones
    }

    val pedido = InscripcionRequestDTO(usuarioId = 1, eventoId = "taller_templado")

    "inscribir guarda la inscripción si hay cupos" {
        val (servicio, _) = crearServicio()

        val resultado = servicio.inscribir(pedido)

        resultado.id shouldBe 10
        resultado.eventoId shouldBe "taller_templado"
        resultado.tituloEvento shouldBe "Taller de templado de chocolate"
    }

    "no se puede inscribir dos veces al mismo evento" {
        val (servicio, repo) = crearServicio(yaInscrito = true)

        shouldThrow<ConflictoException> { servicio.inscribir(pedido) }
        verify(exactly = 0) { repo.save(any()) }
    }

    "no se puede inscribir si el evento no tiene cupos" {
        val (servicio, repo) = crearServicio(inscritos = 20)

        val error = shouldThrow<ConflictoException> { servicio.inscribir(pedido) }
        error.message shouldBe "No quedan cupos para este evento"
        verify(exactly = 0) { repo.save(any()) }
    }

    "cancelar una inscripción que no existe lanza NoEncontradoException" {
        val repo = mockk<InscripcionRepository>()
        every { repo.existsById(99) } returns false
        val servicio = InscripcionService(repo, mockk(), mockk())

        shouldThrow<NoEncontradoException> { servicio.cancelar(99) }
    }
})
