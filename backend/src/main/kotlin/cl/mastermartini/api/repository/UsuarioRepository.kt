package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Rol
import cl.mastermartini.api.model.Usuario
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UsuarioRepository : JpaRepository<Usuario, Long> {
    fun findByCorreo(correo: String): Usuario?
    fun existsByCorreo(correo: String): Boolean
    fun findAllByOrderByIdAsc(): List<Usuario>
    fun countByRol(rol: Rol): Long
}
