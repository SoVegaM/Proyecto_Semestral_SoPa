package cl.mastermartini.api.service

import cl.mastermartini.api.dto.LoginRequestDTO
import cl.mastermartini.api.dto.PerfilRequestDTO
import cl.mastermartini.api.dto.RolRequestDTO
import cl.mastermartini.api.dto.RegistroRequestDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.DatoInvalidoException
import cl.mastermartini.api.exception.NoAutorizadoException
import cl.mastermartini.api.model.GrupoOpcion
import cl.mastermartini.api.model.OpcionNegocio
import cl.mastermartini.api.model.Rol
import cl.mastermartini.api.model.Usuario
import cl.mastermartini.api.repository.OpcionNegocioRepository
import cl.mastermartini.api.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.util.Optional

class UsuarioServiceTest : StringSpec({

    "registrar guarda el correo en minúscula y sin espacios" {
        val repo = mockk<UsuarioRepository>()
        val guardado = slot<Usuario>()
        every { repo.existsByCorreo(any()) } returns false
        every { repo.save(capture(guardado)) } answers { guardado.captured.apply { id = 1 } }

        val resultado = UsuarioService(repo, mockk()).registrar(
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
            UsuarioService(repo, mockk()).registrar(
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
            UsuarioService(repo, mockk()).ingresar(LoginRequestDTO(correo = "ana@correo.cl", clave = "otra"))
        }
    }

    "ingresar con un correo que no existe da el mismo error" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findByCorreo(any()) } returns null

        val error = shouldThrow<NoAutorizadoException> {
            UsuarioService(repo, mockk()).ingresar(LoginRequestDTO(correo = "nadie@correo.cl", clave = "123456"))
        }
        error.message shouldBe "Correo o contraseña incorrectos"
    }

    // Opciones de la tabla opcion_negocio, como las que llegan de la base
    fun opciones(): OpcionNegocioRepository {
        val repo = mockk<OpcionNegocioRepository>()
        every { repo.findAllByOrderByOrdenAsc() } returns listOf(
            OpcionNegocio(grupo = GrupoOpcion.TIPO, valor = "Panadería"),
            OpcionNegocio(grupo = GrupoOpcion.TAMANO, valor = "Grande"),
            OpcionNegocio(grupo = GrupoOpcion.INTERES, valor = "Videos")
        )
        return repo
    }

    fun ana() = Usuario(id = 1, nombre = "Ana", correo = "ana@correo.cl", clave = "123456")

    "el perfil se guarda si todo es de las opciones" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findById(1) } returns Optional.of(ana())
        every { repo.save(any()) } answers { firstArg() }

        val resultado = UsuarioService(repo, opciones()).actualizarPerfil(
            1, PerfilRequestDTO(nombre = "Ana", tipoNegocio = "Panadería", tamanoNegocio = "Grande", intereses = listOf("Videos"))
        )
        resultado.tipoNegocio shouldBe "Panadería"
    }

    "un tipo de negocio que no está en las opciones lanza DatoInvalidoException" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findById(1) } returns Optional.of(ana())

        shouldThrow<DatoInvalidoException> {
            UsuarioService(repo, opciones()).actualizarPerfil(
                1, PerfilRequestDTO(nombre = "Ana", tipoNegocio = "Nave espacial", tamanoNegocio = "Grande", intereses = listOf("Videos"))
            )
        }
        verify(exactly = 0) { repo.save(any()) }
    }

    "intereses con solo espacios lanza DatoInvalidoException" {
        val repo = mockk<UsuarioRepository>()
        every { repo.findById(1) } returns Optional.of(ana())

        val error = shouldThrow<DatoInvalidoException> {
            UsuarioService(repo, opciones()).actualizarPerfil(
                1, PerfilRequestDTO(nombre = "Ana", tipoNegocio = "Panadería", tamanoNegocio = "Grande", intereses = listOf("   "))
            )
        }
        error.message shouldBe "Elige al menos un interés"
    }

    "no se puede quitar el rol al último admin, y se revisa con los admins bloqueados" {
        val repo = mockk<UsuarioRepository>()
        val admin = Usuario(id = 1, nombre = "Admin", correo = "admin@correo.cl", rol = Rol.ADMIN)
        every { repo.findById(1) } returns Optional.of(admin)
        every { repo.bloquearPorRol(Rol.ADMIN) } returns listOf(admin)

        shouldThrow<ConflictoException> {
            UsuarioService(repo, mockk()).cambiarRol(1, RolRequestDTO(rol = Rol.CLIENTE))
        }
        verify(exactly = 1) { repo.bloquearPorRol(Rol.ADMIN) }
        verify(exactly = 0) { repo.save(any()) }
    }

    "registrar un nombre de 2 letras rodeado de espacios lanza DatoInvalidoException" {
        val repo = mockk<UsuarioRepository>()

        shouldThrow<DatoInvalidoException> {
            UsuarioService(repo, mockk()).registrar(RegistroRequestDTO(nombre = "   ab   ", correo = "ab@correo.cl", clave = "123456"))
        }
        verify(exactly = 0) { repo.save(any()) }
    }
})
