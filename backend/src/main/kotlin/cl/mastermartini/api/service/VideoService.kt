package cl.mastermartini.api.service

import cl.mastermartini.api.dto.VideoRequestDTO
import cl.mastermartini.api.dto.VideoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Video
import cl.mastermartini.api.repository.CursoVideoRepository
import cl.mastermartini.api.repository.VideoRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class VideoService(
    private val videoRepository: VideoRepository,
    private val cursoVideoRepository: CursoVideoRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    // Filtro vacío o con solo espacios es lo mismo que no filtrar
    fun listar(categoria: String?, texto: String?): List<VideoResponseDTO> {
        val categoriaFiltro = categoria?.trim()?.takeIf { it.isNotEmpty() }
        val textoFiltro = texto?.trim()?.takeIf { it.isNotEmpty() }
        log.info("Listando videos (categoria={}, texto={})", categoriaFiltro, textoFiltro)
        return videoRepository.buscar(categoriaFiltro, textoFiltro).map { it.aDTO() }
    }

    fun buscarPorId(id: String): VideoResponseDTO = obtener(id).aDTO()

    @Transactional
    fun crear(dto: VideoRequestDTO): VideoResponseDTO {
        val video = Video(id = siguienteId())
        copiarDatos(dto, video)
        val guardado = videoRepository.save(video)
        log.info("Video {} creado: {}", guardado.id, guardado.titulo)
        return guardado.aDTO()
    }

    @Transactional
    fun actualizar(id: String, dto: VideoRequestDTO): VideoResponseDTO {
        val video = obtener(id)
        copiarDatos(dto, video)
        log.info("Video {} actualizado", id)
        return videoRepository.save(video).aDTO()
    }

    // Primero se saca de los cursos, si no MySQL no deja borrarlo
    @Transactional
    fun eliminar(id: String) {
        val video = obtener(id)
        cursoVideoRepository.deleteByVideo_Id(id)
        videoRepository.delete(video)
        log.info("Video {} eliminado", id)
    }

    private fun obtener(id: String): Video =
        videoRepository.findByIdOrNull(id) ?: throw NoEncontradoException("No existe el video $id")

    private fun copiarDatos(dto: VideoRequestDTO, video: Video) {
        val producto = dto.producto.trim()
        video.titulo = dto.titulo.trim()
        video.descripcion = dto.descripcion?.trim()?.takeIf { it.isNotEmpty() } ?: "Video con $producto"
        video.duracion = dto.duracion.trim()
        video.categoria = dto.categoria.trim()
        video.producto = producto
        video.youtubeVideoId = dto.youtubeVideoId.trim()
        video.tipo = requireNotNull(dto.tipo)
    }

    // Sigue la numeración de la app: después de v30 viene v31
    private fun siguienteId(): String {
        val ultimo = videoRepository.findAll()
            .mapNotNull { it.id.removePrefix("v").toIntOrNull() }
            .maxOrNull() ?: 0
        return "v" + (ultimo + 1).toString().padStart(2, '0')
    }
}
