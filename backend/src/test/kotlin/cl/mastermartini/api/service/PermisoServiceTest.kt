package cl.mastermartini.api.service

import cl.mastermartini.api.exception.NoAutorizadoException
import cl.mastermartini.api.exception.SinPermisoException
import cl.mastermartini.api.model.Rol
import cl.mastermartini.api.model.Usuario
import cl.mastermartini.api.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import java.util.Optional

class PermisoServiceTest : StringSpec({

    "una cuenta ADMIN pasa la revisión" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findById(1) } returns
            Optional.of(Usuario(id = 1, nombre = "Admin", correo = "admin@correo.cl", rol = Rol.ADMIN))

        shouldNotThrowAny { PermisoService(repo).revisarAdmin(1) }
    }

    "una cuenta CLIENTE recibe SinPermisoException (403)" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findById(2) } returns
            Optional.of(Usuario(id = 2, nombre = "Ana", correo = "ana@correo.cl", rol = Rol.CLIENTE))

        val error = shouldThrow<SinPermisoException> { PermisoService(repo).revisarAdmin(2) }
        error.message shouldBe "Solo un administrador puede hacer esto"
    }

    "sin el encabezado X-Usuario-Id lanza NoAutorizadoException (401)" {
        shouldThrow<NoAutorizadoException> { PermisoService(mockk()).revisarAdmin(null) }
    }

    "una cuenta que no existe lanza NoAutorizadoException (401)" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findById(99) } returns Optional.empty()

        shouldThrow<NoAutorizadoException> { PermisoService(repo).revisarAdmin(99) }
    }
})
