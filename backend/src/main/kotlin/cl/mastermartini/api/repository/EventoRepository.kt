package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Evento
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface EventoRepository : JpaRepository<Evento, String> {
    fun findAllByOrderByFechaAsc(): List<Evento>

    // Trae el evento y lo bloquea hasta que termina la transacción (SELECT ... FOR UPDATE).
    // Si llegan varias inscripciones juntas, MySQL las atiende de a una y nadie se pasa de los cupos
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM Evento e WHERE e.id = :id")
    fun buscarYBloquear(@Param("id") id: String): Evento?
}
