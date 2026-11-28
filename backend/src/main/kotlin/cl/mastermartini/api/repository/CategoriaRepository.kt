package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Categoria
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CategoriaRepository : JpaRepository<Categoria, Int> {
    fun findAllByOrderByOrdenAsc(): List<Categoria>
    fun existsByNombre(nombre: String): Boolean
}
