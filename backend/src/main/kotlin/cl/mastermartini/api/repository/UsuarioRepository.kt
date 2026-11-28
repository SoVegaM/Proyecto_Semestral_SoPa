package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Rol
import cl.mastermartini.api.model.Usuario
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface UsuarioRepository : JpaRepository<Usuario, Long> {
    fun findByCorreo(correo: String): Usuario?
    fun existsByCorreo(correo: String): Boolean
    fun findAllByOrderByIdAsc(): List<Usuario>

    // Trae y bloquea todas las cuentas con ese rol hasta que termina la transacción.
    // Así dos admins no se pueden quitar el rol al mismo tiempo y dejar la app sin admin
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Usuario u WHERE u.rol = :rol ORDER BY u.id")
    fun bloquearPorRol(@Param("rol") rol: Rol): List<Usuario>
}
