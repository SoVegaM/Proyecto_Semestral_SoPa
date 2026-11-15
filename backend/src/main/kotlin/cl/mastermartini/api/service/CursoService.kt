package cl.mastermartini.api.service

import cl.mastermartini.api.dto.CursoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.repository.CursoRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class CursoService(private val cursoRepository: CursoRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun listar(): List<CursoResponseDTO> {
        log.info("Listando cursos")
        return cursoRepository.findAllByOrderByIdAsc().map { it.aDTO() }
    }

    fun buscarPorId(id: String): CursoResponseDTO {
        val curso = cursoRepository.findByIdOrNull(id)
            ?: throw NoEncontradoException("No existe el curso $id")
        return curso.aDTO()
    }
}
