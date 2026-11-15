package cl.mastermartini.api.service

import cl.mastermartini.api.dto.LoginRequestDTO
import cl.mastermartini.api.dto.RegistroRequestDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.NoAutorizadoException
import cl.mastermartini.api.model.Usuario
import cl.mastermartini.api.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify

class UsuarioServiceTest : StringSpec({

    "registrar guarda el correo en minúscula y sin espacios" {
        val repo = mockk<UsuarioRepository>()
        val guardado = slot<Usuario>()
        every { repo.existsByCorreo(any()) } returns false
        every { repo.save(capture(guardado)) } answers { guardado.captured.apply { id = 1 } }

        val resultado = UsuarioService(repo).registrar(
            RegistroRequestDTO(nombre = " Ana ", correo = " Ana@Correo.CL ", clave = "123456")
        )

        guardado.captured.correo shouldBe "ana@correo.cl"
        resultado.nombre shouldBe "Ana"
        resultado.id shouldBe 1
    }

    "registrar con un correo que ya existe lanza ConflictoException" {
        val repo = mockk<UsuarioRepository>()
        every { repo.existsByCorreo("ana@correo.cl") } returns true

        shouldThrow<ConflictoException> {
            UsuarioService(repo).registrar(
                RegistroRequestDTO(nombre = "Ana", correo = "ana@correo.cl", clave = "123456")
            )
        }
        verify(exactly = 0) { repo.save(any()) }
    }

    "ingresar con la contraseña equivocada lanza NoAutorizadoException" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findByCorreo("ana@correo.cl") } returns
            Usuario(id = 1, nombre = "Ana", correo = "ana@correo.cl", clave = "123456")

        shouldThrow<NoAutorizadoException> {
            UsuarioService(repo).ingresar(LoginRequestDTO(correo = "ana@correo.cl", clave = "otra"))
        }
    }

    "ingresar con un correo que no existe da el mismo error" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findByCorreo(any()) } returns null

        val error = shouldThrow<NoAutorizadoException> {
            UsuarioService(repo).ingresar(LoginRequestDTO(correo = "nadie@correo.cl", clave = "123456"))
        }
        error.message shouldBe "Correo o contraseña incorrectos"
    }
})
