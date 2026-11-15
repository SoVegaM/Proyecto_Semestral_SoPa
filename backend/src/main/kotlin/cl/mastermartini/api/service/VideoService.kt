package cl.mastermartini.api.service

import cl.mastermartini.api.dto.VideoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.repository.VideoRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class VideoService(private val videoRepository: VideoRepository) {

    private val log = LoggerFactory.getLogger(javaClass)

    // Filtro vacío o con solo espacios es lo mismo que no filtrar
    fun listar(categoria: String?, texto: String?): List<VideoResponseDTO> {
        val categoriaFiltro = categoria?.trim()?.takeIf { it.isNotEmpty() }
        val textoFiltro = texto?.trim()?.takeIf { it.isNotEmpty() }
        log.info("Listando videos (categoria={}, texto={})", categoriaFiltro, textoFiltro)
        return videoRepository.buscar(categoriaFiltro, textoFiltro).map { it.aDTO() }
    }

    fun buscarPorId(id: String): VideoResponseDTO {
        val video = videoRepository.findByIdOrNull(id)
            ?: throw NoEncontradoException("No existe el video $id")
        return video.aDTO()
    }
}
