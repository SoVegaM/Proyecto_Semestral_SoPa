package cl.mastermartini.api.service

import cl.mastermartini.api.exception.NoAutorizadoException
import cl.mastermartini.api.exception.SinPermisoException
import cl.mastermartini.api.model.Rol
import cl.mastermartini.api.repository.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

// Encabezado donde la app manda el id de la cuenta que ingresó
const val ENCABEZADO_USUARIO = "X-Usuario-Id"
const val DESCRIPCION_ADMIN = "Id de la cuenta ADMIN que hace el pedido. La app lo manda sola"

// Revisa que quien llama a un endpoint de admin sea de verdad ADMIN.
// Así no basta con esconder la opción en la app: desde Swagger o Postman tampoco se puede
@Service
@Transactional(readOnly = true)
class PermisoService(private val usuarioRepository: UsuarioRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun revisarAdmin(usuarioId: Long?) {
        // 401: no dijo quién es
        if (usuarioId == null) {
            throw NoAutorizadoException("Ingresa con una cuenta de administrador")
        }
        // 401: dice ser una cuenta que no existe
        val usuario = usuarioRepository.findByIdOrNull(usuarioId)
            ?: throw NoAutorizadoException("La cuenta que hace el pedido no existe")
        // 403: la cuenta existe pero es CLIENTE
        if (usuario.rol != Rol.ADMIN) {
            log.warn("El usuario {} intentó usar un endpoint de admin", usuarioId)
            throw SinPermisoException("Solo un administrador puede hacer esto")
        }
    }
}
