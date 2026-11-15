package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Evento
import java.time.LocalDate

data class EventoResponseDTO(
    val id: String,
    val titulo: String,
    val detalle: String,
    val fecha: LocalDate,
    val cupos: Int,
    val cuposDisponibles: Int
)

fun Evento.aDTO(inscritos: Long) = EventoResponseDTO(
    id = id,
    titulo = titulo,
    detalle = detalle,
    fecha = fecha,
    cupos = cupos,
    cuposDisponibles = (cupos - inscritos).toInt().coerceAtLeast(0)
)
