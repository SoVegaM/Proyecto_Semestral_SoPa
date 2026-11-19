package cl.mastermartini.api.service

import cl.mastermartini.api.dto.CategoriaResponseDTO
import cl.mastermartini.api.dto.OpcionesNegocioResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.model.GrupoOpcion
import cl.mastermartini.api.repository.CategoriaRepository
import cl.mastermartini.api.repository.OpcionNegocioRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

// Listas que usa la app: categorías de videos y opciones del Perfil de negocio
@Service
@Transactional(readOnly = true)
class CatalogoService(
    private val categoriaRepository: CategoriaRepository,
    private val opcionNegocioRepository: OpcionNegocioRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun listarCategorias(): List<CategoriaResponseDTO> {
        log.info("Listando categorías")
        return categoriaRepository.findAllByOrderByOrdenAsc().map { it.aDTO() }
    }

    fun opcionesNegocio(): OpcionesNegocioResponseDTO {
        log.info("Listando opciones del perfil de negocio")
        val porGrupo = opcionNegocioRepository.findAllByOrderByOrdenAsc().groupBy({ it.grupo }, { it.valor })
        return OpcionesNegocioResponseDTO(
            tipos = porGrupo[GrupoOpcion.TIPO].orEmpty(),
            tamanos = porGrupo[GrupoOpcion.TAMANO].orEmpty(),
            intereses = porGrupo[GrupoOpcion.INTERES].orEmpty()
        )
    }
}
