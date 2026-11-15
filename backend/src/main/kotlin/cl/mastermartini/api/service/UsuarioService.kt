package cl.mastermartini.api.service

import cl.mastermartini.api.dto.LoginRequestDTO
import cl.mastermartini.api.dto.PerfilRequestDTO
import cl.mastermartini.api.dto.RegistroRequestDTO
import cl.mastermartini.api.dto.RolRequestDTO
import cl.mastermartini.api.dto.UsuarioResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.NoAutorizadoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Rol
import cl.mastermartini.api.model.Usuario
import cl.mastermartini.api.repository.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class UsuarioService(private val usuarioRepository: UsuarioRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun registrar(dto: RegistroRequestDTO): UsuarioResponseDTO {
        val correo = normalizarCorreo(dto.correo)
        if (usuarioRepository.existsByCorreo(correo)) {
            log.warn("Registro rechazado, el correo {} ya existe", correo)
            throw ConflictoException("Ya existe una cuenta con ese correo")
        }
        // Por ahora la clave se guarda tal cual, después se cambia a BCrypt
        val usuario = usuarioRepository.save(
            Usuario(nombre = dto.nombre.trim(), correo = correo, clave = dto.clave)
        )
        log.info("Usuario registrado con id {}", usuario.id)
        return usuario.aDTO()
    }

    @Transactional(readOnly = true)
    fun ingresar(dto: LoginRequestDTO): UsuarioResponseDTO {
        val usuario = usuarioRepository.findByCorreo(normalizarCorreo(dto.correo))
        // El mismo mensaje en los dos casos, así no se sabe qué correos existen
        if (usuario == null || usuario.clave != dto.clave) {
            log.warn("Ingreso fallido para {}", dto.correo)
            throw NoAutorizadoException("Correo o contraseña incorrectos")
        }
        log.info("Ingreso correcto del usuario {}", usuario.id)
        return usuario.aDTO()
    }

    @Transactional(readOnly = true)
    fun buscarPorId(id: Long): UsuarioResponseDTO = obtener(id).aDTO()

    fun actualizarPerfil(id: Long, dto: PerfilRequestDTO): UsuarioResponseDTO {
        val usuario = obtener(id)
        usuario.nombre = dto.nombre.trim()
        usuario.tipoNegocio = dto.tipoNegocio?.trim()?.takeIf { it.isNotEmpty() }
        usuario.tamanoNegocio = dto.tamanoNegocio?.trim()?.takeIf { it.isNotEmpty() }
        usuario.detalleNegocio = dto.detalleNegocio?.trim()?.takeIf { it.isNotEmpty() }
        usuario.intereses.clear()
        usuario.intereses.addAll(dto.intereses.map { it.trim() }.filter { it.isNotEmpty() })
        log.info("Perfil del usuario {} actualizado", id)
        return usuarioRepository.save(usuario).aDTO()
    }

    // Lo que sigue es para la pantalla de Administración

    @Transactional(readOnly = true)
    fun listar(): List<UsuarioResponseDTO> = usuarioRepository.findAllByOrderByIdAsc().map { it.aDTO() }

    fun cambiarRol(id: Long, dto: RolRequestDTO): UsuarioResponseDTO {
        val usuario = obtener(id)
        val nuevoRol = requireNotNull(dto.rol)
        if (usuario.rol == Rol.ADMIN && nuevoRol != Rol.ADMIN) {
            revisarQueNoSeaElUltimoAdmin()
        }
        usuario.rol = nuevoRol
        log.info("Usuario {} ahora es {}", id, nuevoRol)
        return usuarioRepository.save(usuario).aDTO()
    }

    // Sus inscripciones e intereses se borran solos (ON DELETE CASCADE en MySQL)
    fun eliminar(id: Long) {
        val usuario = obtener(id)
        if (usuario.rol == Rol.ADMIN) {
            revisarQueNoSeaElUltimoAdmin()
        }
        usuarioRepository.delete(usuario)
        log.info("Usuario {} eliminado", id)
    }

    // Si no, la app se queda sin nadie que pueda administrarla
    private fun revisarQueNoSeaElUltimoAdmin() {
        if (usuarioRepository.countByRol(Rol.ADMIN) <= 1) {
            throw ConflictoException("Tiene que quedar al menos un administrador")
        }
    }

    private fun obtener(id: Long): Usuario =
        usuarioRepository.findByIdOrNull(id) ?: throw NoEncontradoException("No existe el usuario $id")

    private fun normalizarCorreo(correo: String) = correo.trim().lowercase()
}
