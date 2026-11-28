package cl.mastermartini.api.service

import cl.mastermartini.api.dto.VideoRequestDTO
import cl.mastermartini.api.dto.VideoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.DatoInvalidoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Video
import cl.mastermartini.api.repository.CategoriaRepository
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
    private val cursoVideoRepository: CursoVideoRepository,
    private val categoriaRepository: CategoriaRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    // Filtro vacío o con solo espacios es lo mismo que no filtrar
    fun listar(categoria: String?, texto: String?): List<VideoResponseDTO> {
        val categoriaFiltro = categoria?.trim()?.takeIf { it.isNotEmpty() }
        // En LIKE, % y _ son comodines: buscar "%" devolvía todos los videos
        val textoFiltro = texto?.trim()?.takeIf { it.isNotEmpty() }
            ?.replace("!", "!!")?.replace("%", "!%")?.replace("_", "!_")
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

    // Primero se saca de los cursos, si no MySQL no deja borrarlo.
    // Después se vuelven a numerar los videos de esos cursos: si se borraba el 2 de 3, quedaba 1, 3
    @Transactional
    fun eliminar(id: String) {
        val video = obtener(id)
        val cursosDelVideo = cursoVideoRepository.findByVideo_Id(id).mapNotNull { it.curso }.distinctBy { it.id }
        // Un curso necesita al menos un video (igual que al crearlo). Si este es el único, no se borra
        val cursoQueQuedaVacio = cursosDelVideo.firstOrNull { cursoVideoRepository.countByCurso_Id(it.id) <= 1 }
        if (cursoQueQuedaVacio != null) {
            throw ConflictoException("Es el único video del curso '${cursoQueQuedaVacio.titulo}'. Edita o borra el curso primero")
        }
        val cursos = cursosDelVideo.map { it.id }
        cursoVideoRepository.deleteByVideo_Id(id)
        cursos.forEach { cursoId ->
            cursoVideoRepository.findByCurso_IdOrderByOrdenAsc(cursoId)
                .forEachIndexed { indice, cursoVideo -> cursoVideo.orden = indice + 1 }
        }
        videoRepository.delete(video)
        log.info("Video {} eliminado", id)
    }

    private fun obtener(id: String): Video =
        videoRepository.findByIdOrNull(id) ?: throw NoEncontradoException("No existe el video $id")

    private fun copiarDatos(dto: VideoRequestDTO, video: Video) {
        // La categoría tiene que ser una de la tabla categoria, las mismas de los filtros de Inicio
        if (!categoriaRepository.existsByNombre(dto.categoria.trim())) {
            throw DatoInvalidoException("La categoría '${dto.categoria.trim()}' no existe")
        }
        // "0:00" pasa el formato m:ss, pero un video no dura cero segundos
        if (dto.duracion.trim().split(":").all { it.toInt() == 0 }) {
            throw DatoInvalidoException("La duración no puede ser 0:00")
        }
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
