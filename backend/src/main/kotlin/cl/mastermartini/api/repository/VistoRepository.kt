package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Visto
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface VistoRepository : JpaRepository<Visto, Long> {
    // El último visto primero, para "Seguir viendo"
    fun findByUsuario_IdOrderByFechaDesc(usuarioId: Long): List<Visto>
    fun findByUsuario_IdAndVideo_Id(usuarioId: Long, videoId: String): Visto?
}
