package cl.mastermartini.api.service

import cl.mastermartini.api.dto.EventoRequestDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.DatoInvalidoException
import cl.mastermartini.api.model.Evento
import cl.mastermartini.api.repository.EventoRepository
import cl.mastermartini.api.repository.InscripcionRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.time.LocalDate

class EventoServiceTest : StringSpec({

    val ayer = LocalDate.now().minusDays(1)
    val enUnMes = LocalDate.now().plusMonths(1)

    "crear un evento con fecha pasada lanza DatoInvalidoException" {
        val eventos = mockk<EventoRepository>()

        val error = shouldThrow<DatoInvalidoException> {
            EventoService(eventos, mockk()).crear(EventoRequestDTO(titulo = "Taller", detalle = "x", fecha = ayer, cupos = 10))
        }
        error.message shouldBe "La fecha del evento ya pasó"
        verify(exactly = 0) { eventos.save(any()) }
    }

    "editar un evento que ya pasó dejando la misma fecha se permite" {
        val eventos = mockk<EventoRepository>()
        val inscripciones = mockk<InscripcionRepository>()
        val pasado = Evento(id = "taller", titulo = "Taller", detalle = "x", fecha = ayer, cupos = 10)
        every { eventos.buscarYBloquear("taller") } returns pasado
        every { inscripciones.countByEvento_Id("taller") } returns 0
        every { eventos.save(any()) } answers { firstArg() }

        val resultado = EventoService(eventos, inscripciones)
            .actualizar("taller", EventoRequestDTO(titulo = "Taller nuevo", detalle = "x", fecha = ayer, cupos = 10))

        resultado.titulo shouldBe "Taller nuevo"
    }

    "editar un evento cambiando la fecha a una pasada lanza DatoInvalidoException" {
        val eventos = mockk<EventoRepository>()
        every { eventos.buscarYBloquear("taller") } returns
            Evento(id = "taller", titulo = "Taller", detalle = "x", fecha = enUnMes, cupos = 10)

        shouldThrow<DatoInvalidoException> {
            EventoService(eventos, mockk()).actualizar("taller", EventoRequestDTO(titulo = "Taller", detalle = "x", fecha = ayer, cupos = 10))
        }
    }

    "bajar los cupos por debajo de los inscritos lanza ConflictoException" {
        val eventos = mockk<EventoRepository>()
        val inscripciones = mockk<InscripcionRepository>()
        every { eventos.buscarYBloquear("taller") } returns
            Evento(id = "taller", titulo = "Taller", detalle = "x", fecha = enUnMes, cupos = 10)
        every { inscripciones.countByEvento_Id("taller") } returns 5

        shouldThrow<ConflictoException> {
            EventoService(eventos, inscripciones).actualizar("taller", EventoRequestDTO(titulo = "Taller", detalle = "x", fecha = enUnMes, cupos = 4))
        }
        verify(exactly = 0) { eventos.save(any()) }
    }
})
