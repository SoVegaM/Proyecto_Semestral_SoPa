package cl.mastermartini.api.service

import cl.mastermartini.api.dto.InscripcionRequestDTO
import cl.mastermartini.api.dto.InscripcionResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Inscripcion
import cl.mastermartini.api.repository.EventoRepository
import cl.mastermartini.api.repository.InscripcionRepository
import cl.mastermartini.api.repository.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional
class InscripcionService(
    private val inscripcionRepository: InscripcionRepository,
    private val usuarioRepository: UsuarioRepository,
    private val eventoRepository: EventoRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    @Transactional(readOnly = true)
    fun listarPorUsuario(usuarioId: Long): List<InscripcionResponseDTO> {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw NoEncontradoException("No existe el usuario $usuarioId")
        }
        return inscripcionRepository.findByUsuario_IdOrderByFechaDesc(usuarioId).map { it.aDTO() }
    }

    // Para el admin: quiénes se inscribieron, en el orden en que llegaron
    @Transactional(readOnly = true)
    fun listarPorEvento(eventoId: String): List<InscripcionResponseDTO> {
        if (!eventoRepository.existsById(eventoId)) {
            throw NoEncontradoException("No existe el evento $eventoId")
        }
        return inscripcionRepository.findByEvento_IdOrderByFechaAsc(eventoId).map { it.aDTO() }
    }

    // Si varias personas se inscriben al mismo tiempo, se atienden de a una:
    // 1. Lo primero es bloquear el evento, así las demás esperan su turno.
    // 2. READ_COMMITTED hace que cada consulta vea lo último guardado. Si no, MySQL usa una
    //    "foto" de la base tomada al principio y todas cuentan 0 inscritos (10 entraban a 1 cupo)
    @Transactional(isolation = Isolation.READ_COMMITTED)
    fun inscribir(dto: InscripcionRequestDTO): InscripcionResponseDTO {
        val evento = eventoRepository.buscarYBloquear(dto.eventoId)
            ?: throw NoEncontradoException("No existe el evento ${dto.eventoId}")
        // El @NotNull del DTO ya revisó que venga
        val usuarioId = requireNotNull(dto.usuarioId)
        val usuario = usuarioRepository.findByIdOrNull(usuarioId)
            ?: throw NoEncontradoException("No existe el usuario $usuarioId")

        if (evento.fecha.isBefore(LocalDate.now())) {
            throw ConflictoException("Este evento ya pasó, no se puede inscribir")
        }
        if (inscripcionRepository.existsByUsuario_IdAndEvento_Id(usuarioId, evento.id)) {
            throw ConflictoException("Ya estás inscrito en este evento")
        }
        if (inscripcionRepository.countByEvento_Id(evento.id) >= evento.cupos) {
            throw ConflictoException("No quedan cupos para este evento")
        }

        val inscripcion = inscripcionRepository.save(Inscripcion(usuario = usuario, evento = evento))
        log.info("Usuario {} inscrito en {}", usuarioId, evento.id)
        return inscripcion.aDTO()
    }

    fun cancelar(id: Long) {
        if (!inscripcionRepository.existsById(id)) {
            throw NoEncontradoException("No existe la inscripción $id")
        }
        inscripcionRepository.deleteById(id)
        log.info("Inscripción {} cancelada", id)
    }
}
