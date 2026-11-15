package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Inscripcion
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InscripcionRepository : JpaRepository<Inscripcion, Long> {
    // El "_" indica que se busca por el id del usuario o del evento relacionado
    fun findByUsuario_IdOrderByFechaDesc(usuarioId: Long): List<Inscripcion>
    fun existsByUsuario_IdAndEvento_Id(usuarioId: Long, eventoId: String): Boolean
    fun countByEvento_Id(eventoId: String): Long

    // Para que el admin vea quiénes se inscribieron, y para borrar un evento con sus inscripciones
    fun findByEvento_IdOrderByFechaAsc(eventoId: String): List<Inscripcion>
    fun deleteByEvento_Id(eventoId: String)
}
