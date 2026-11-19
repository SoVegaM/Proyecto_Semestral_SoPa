package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Guardado
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface GuardadoRepository : JpaRepository<Guardado, Long> {
    // El más nuevo primero, como se ve en Mis guardados
    fun findByUsuario_IdOrderByFechaDesc(usuarioId: Long): List<Guardado>
    fun findByUsuario_IdAndVideo_Id(usuarioId: Long, videoId: String): Guardado?
}
