package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Curso
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CursoRepository : JpaRepository<Curso, String> {
    fun findAllByOrderByIdAsc(): List<Curso>
}
