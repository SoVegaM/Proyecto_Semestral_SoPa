package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Evento
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface EventoRepository : JpaRepository<Evento, String> {
    fun findAllByOrderByFechaAsc(): List<Evento>
}
