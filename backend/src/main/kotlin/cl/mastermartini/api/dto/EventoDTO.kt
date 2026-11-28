package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Evento
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDate

// Agregar o editar un evento (admin). El id se arma con el título
data class EventoRequestDTO(
    @field:NotBlank(message = "Ingresa el título")
    @field:Size(max = 150, message = "Máximo 150 caracteres")
    val titulo: String = "",

    @field:NotBlank(message = "Ingresa el detalle")
    @field:Size(max = 255, message = "Máximo 255 caracteres")
    val detalle: String = "",

    // Llega como "2026-12-15"
    @field:NotNull(message = "Elige la fecha")
    val fecha: LocalDate? = null,

    @field:NotNull(message = "Ingresa los cupos")
    @field:Min(value = 1, message = "Debe tener al menos 1 cupo")
    @field:Max(value = 9999, message = "Máximo 9999 cupos")
    val cupos: Int? = null
)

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
