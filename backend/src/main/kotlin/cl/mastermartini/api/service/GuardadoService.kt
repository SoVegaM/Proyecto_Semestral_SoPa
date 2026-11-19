package cl.mastermartini.api.service

import cl.mastermartini.api.dto.GuardadoResponseDTO
import cl.mastermartini.api.dto.NotaRequestDTO
import cl.mastermartini.api.dto.VistoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Guardado
import cl.mastermartini.api.model.Usuario
import cl.mastermartini.api.model.Video
import cl.mastermartini.api.model.Visto
import cl.mastermartini.api.repository.GuardadoRepository
import cl.mastermartini.api.repository.UsuarioRepository
import cl.mastermartini.api.repository.VideoRepository
import cl.mastermartini.api.repository.VistoRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

// Mis guardados (con nota) y videos vistos de cada cuenta
@Service
@Transactional
class GuardadoService(
    private val guardadoRepository: GuardadoRepository,
    private val vistoRepository: VistoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val videoRepository: VideoRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional(readOnly = true)
    fun listarGuardados(usuarioId: Long): List<GuardadoResponseDTO> {
        revisarUsuario(usuarioId)
        return guardadoRepository.findByUsuario_IdOrderByFechaDesc(usuarioId).map { it.aDTO() }
    }

    fun guardar(usuarioId: Long, videoId: String): GuardadoResponseDTO {
        val usuario = obtenerUsuario(usuarioId)
        val video = obtenerVideo(videoId)
        if (guardadoRepository.findByUsuario_IdAndVideo_Id(usuarioId, videoId) != null) {
            throw ConflictoException("Este video ya está en tus guardados")
        }
        val guardado = guardadoRepository.save(Guardado(usuario = usuario, video = video))
        log.info("Usuario {} guardó el video {}", usuarioId, videoId)
        return guardado.aDTO()
    }

    fun editarNota(usuarioId: Long, videoId: String, dto: NotaRequestDTO): GuardadoResponseDTO {
        val guardado = obtenerGuardado(usuarioId, videoId)
        guardado.nota = dto.nota.trim()
        log.info("Usuario {} editó la nota del video {}", usuarioId, videoId)
        return guardadoRepository.save(guardado).aDTO()
    }

    fun quitar(usuarioId: Long, videoId: String) {
        guardadoRepository.delete(obtenerGuardado(usuarioId, videoId))
        log.info("Usuario {} quitó el video {} de sus guardados", usuarioId, videoId)
    }

    @Transactional(readOnly = true)
    fun listarVistos(usuarioId: Long): List<VistoResponseDTO> {
        revisarUsuario(usuarioId)
        return vistoRepository.findByUsuario_IdOrderByFechaDesc(usuarioId).map { it.aDTO() }
    }

    // Si ya lo había visto solo se actualiza la fecha, así queda primero en "Seguir viendo"
    fun marcarVisto(usuarioId: Long, videoId: String): VistoResponseDTO {
        val existente = vistoRepository.findByUsuario_IdAndVideo_Id(usuarioId, videoId)
        val visto = if (existente != null) {
            existente.apply { fecha = LocalDateTime.now() }
        } else {
            Visto(usuario = obtenerUsuario(usuarioId), video = obtenerVideo(videoId))
        }
        return vistoRepository.save(visto).aDTO()
    }

    private fun obtenerGuardado(usuarioId: Long, videoId: String): Guardado =
        guardadoRepository.findByUsuario_IdAndVideo_Id(usuarioId, videoId)
            ?: throw NoEncontradoException("El video $videoId no está en tus guardados")

    private fun revisarUsuario(usuarioId: Long) {
        if (!usuarioRepository.existsById(usuarioId)) throw NoEncontradoException("No existe el usuario $usuarioId")
    }

    private fun obtenerUsuario(usuarioId: Long): Usuario =
        usuarioRepository.findByIdOrNull(usuarioId) ?: throw NoEncontradoException("No existe el usuario $usuarioId")

    private fun obtenerVideo(videoId: String): Video =
        videoRepository.findByIdOrNull(videoId) ?: throw NoEncontradoException("No existe el video $videoId")
}
