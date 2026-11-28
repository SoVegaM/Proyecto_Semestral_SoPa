package cl.mastermartini.api.service

import cl.mastermartini.api.dto.CursoRequestDTO
import cl.mastermartini.api.dto.CursoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.DatoInvalidoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Curso
import cl.mastermartini.api.model.CursoVideo
import cl.mastermartini.api.repository.CategoriaRepository
import cl.mastermartini.api.repository.CursoRepository
import cl.mastermartini.api.repository.VideoRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class CursoService(
    private val cursoRepository: CursoRepository,
    private val videoRepository: VideoRepository,
    private val categoriaRepository: CategoriaRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    fun listar(): List<CursoResponseDTO> {
        log.info("Listando cursos")
        return cursoRepository.findAllByOrderByIdAsc().map { it.aDTO() }
    }

    fun buscarPorId(id: String): CursoResponseDTO = obtener(id).aDTO()

    @Transactional
    fun crear(dto: CursoRequestDTO): CursoResponseDTO {
        val curso = Curso(id = siguienteId())
        copiarDatos(dto, curso)
        asignarVideos(curso, dto.videoIds)
        val guardado = cursoRepository.save(curso)
        log.info("Curso {} creado con {} videos", guardado.id, guardado.videos.size)
        return guardado.aDTO()
    }

    @Transactional
    fun actualizar(id: String, dto: CursoRequestDTO): CursoResponseDTO {
        val curso = obtener(id)
        copiarDatos(dto, curso)
        // Se borran los videos de antes y se guardan los nuevos en su orden.
        // El flush borra las filas viejas antes de insertar, si no chocan con las nuevas
        curso.videos.clear()
        cursoRepository.saveAndFlush(curso)
        asignarVideos(curso, dto.videoIds)
        log.info("Curso {} actualizado", id)
        return cursoRepository.save(curso).aDTO()
    }

    // Sus filas de curso_video se borran solas (orphanRemoval). Los videos no se tocan
    @Transactional
    fun eliminar(id: String) {
        cursoRepository.delete(obtener(id))
        log.info("Curso {} eliminado", id)
    }

    private fun obtener(id: String): Curso =
        cursoRepository.findByIdOrNull(id) ?: throw NoEncontradoException("No existe el curso $id")

    private fun copiarDatos(dto: CursoRequestDTO, curso: Curso) {
        if (!categoriaRepository.existsByNombre(dto.categoria.trim())) {
            throw DatoInvalidoException("La categoría '${dto.categoria.trim()}' no existe")
        }
        curso.titulo = dto.titulo.trim()
        curso.categoria = dto.categoria.trim()
        curso.descripcion = dto.descripcion.trim()
    }

    private fun asignarVideos(curso: Curso, videoIds: List<String>) {
        if (videoIds.toSet().size != videoIds.size) {
            throw DatoInvalidoException("Un video no puede estar dos veces en el mismo curso")
        }
        val videos = videoRepository.findAllById(videoIds).associateBy { it.id }
        val faltantes = videoIds.filterNot { it in videos }
        if (faltantes.isNotEmpty()) {
            throw DatoInvalidoException("No existen los videos: ${faltantes.joinToString()}")
        }
        videoIds.forEachIndexed { indice, videoId ->
            curso.videos.add(CursoVideo(curso = curso, video = videos[videoId], orden = indice + 1))
        }
    }

    // Sigue la numeración de la app: después de c6 viene c7
    private fun siguienteId(): String {
        val ultimo = cursoRepository.findAll()
            .mapNotNull { it.id.removePrefix("c").toIntOrNull() }
            .maxOrNull() ?: 0
        return "c${ultimo + 1}"
    }
}
