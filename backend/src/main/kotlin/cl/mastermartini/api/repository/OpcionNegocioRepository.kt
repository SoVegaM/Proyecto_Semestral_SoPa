package cl.mastermartini.api.repository

import cl.mastermartini.api.model.OpcionNegocio
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface OpcionNegocioRepository : JpaRepository<OpcionNegocio, Int> {
    fun findAllByOrderByOrdenAsc(): List<OpcionNegocio>
}
