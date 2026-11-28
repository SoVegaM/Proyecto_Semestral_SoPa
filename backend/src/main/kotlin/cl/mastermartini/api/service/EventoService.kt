package cl.mastermartini.api.service

import cl.mastermartini.api.dto.EventoRequestDTO
import cl.mastermartini.api.dto.EventoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.exception.ConflictoException
import cl.mastermartini.api.exception.DatoInvalidoException
import cl.mastermartini.api.exception.NoEncontradoException
import cl.mastermartini.api.model.Evento
import cl.mastermartini.api.repository.EventoRepository
import cl.mastermartini.api.repository.InscripcionRepository
import org.slf4j.LoggerFactory
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional
import java.text.Normalizer
import java.time.LocalDate

@Service
@Transactional(readOnly = true)
class EventoService(
    private val eventoRepository: EventoRepository,
    private val inscripcionRepository: InscripcionRepository
) {

    private val log = LoggerFactory.getLogger(javaClass)

    // Cada evento va con los cupos que le quedan
    fun listar(): List<EventoResponseDTO> {
        log.info("Listando eventos")
        return eventoRepository.findAllByOrderByFechaAsc().map { it.aDTO(inscritos(it.id)) }
    }

    fun buscarPorId(id: String): EventoResponseDTO {
        val evento = obtener(id)
        return evento.aDTO(inscritos(id))
    }

    @Transactional
    fun crear(dto: EventoRequestDTO): EventoResponseDTO {
        revisarFecha(requireNotNull(dto.fecha))
        val evento = Evento(id = crearId(dto.titulo))
        copiarDatos(dto, evento)
        val guardado = eventoRepository.save(evento)
        log.info("Evento {} creado", guardado.id)
        return guardado.aDTO(0)
    }

    // Igual que al inscribir: bloquea el evento primero y lee lo último guardado
    @Transactional(isolation = Isolation.READ_COMMITTED)
    fun actualizar(id: String, dto: EventoRequestDTO): EventoResponseDTO {
        // Bloqueado, así nadie se inscribe justo mientras se cambian los cupos
        val evento = eventoRepository.buscarYBloquear(id) ?: throw NoEncontradoException("No existe el evento $id")
        // Si se deja la misma fecha no se revisa, aunque ya haya pasado
        if (dto.fecha != evento.fecha) revisarFecha(requireNotNull(dto.fecha))
        val inscritos = inscritos(id)
        // No se puede dejar a gente inscrita sin cupo
        if (requireNotNull(dto.cupos) < inscritos) {
            throw ConflictoException("Ya hay $inscritos inscritos, los cupos no pueden ser menos")
        }
        copiarDatos(dto, evento)
        log.info("Evento {} actualizado", id)
        return eventoRepository.save(evento).aDTO(inscritos)
    }

    // Se borran también sus inscripciones. La app avisa antes cuántas hay
    @Transactional
    fun eliminar(id: String) {
        val evento = obtener(id)
        inscripcionRepository.deleteByEvento_Id(id)
        eventoRepository.delete(evento)
        log.info("Evento {} eliminado junto con sus inscripciones", id)
    }

    private fun obtener(id: String): Evento =
        eventoRepository.findByIdOrNull(id) ?: throw NoEncontradoException("No existe el evento $id")

    private fun revisarFecha(fecha: LocalDate) {
        if (fecha.isBefore(LocalDate.now())) throw DatoInvalidoException("La fecha del evento ya pasó")
    }

    private fun inscritos(eventoId: String) = inscripcionRepository.countByEvento_Id(eventoId)

    private fun copiarDatos(dto: EventoRequestDTO, evento: Evento) {
        evento.titulo = dto.titulo.trim()
        evento.detalle = dto.detalle.trim()
        evento.fecha = requireNotNull(dto.fecha)
        evento.cupos = requireNotNull(dto.cupos)
    }

    // Igual que los ids que ya existen: "Taller de Templado" queda "taller_de_templado".
    // Si ya existe se le agrega un número al final
    private fun crearId(titulo: String): String {
        val base = Normalizer.normalize(titulo, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(35)
            .ifEmpty { "evento" }
        var id = base
        var numero = 2
        while (eventoRepository.existsById(id)) {
            id = "${base}_$numero"
            numero++
        }
        return id
    }
}
