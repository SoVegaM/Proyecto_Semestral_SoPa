package cl.mastermartini.api.service

import cl.mastermartini.api.dto.EventoResponseDTO
import cl.mastermartini.api.dto.aDTO
import cl.mastermartini.api.repository.EventoRepository
import cl.mastermartini.api.repository.InscripcionRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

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
        return eventoRepository.findAllByOrderByFechaAsc().map { evento ->
            evento.aDTO(inscritos = inscripcionRepository.countByEvento_Id(evento.id))
        }
    }
}
