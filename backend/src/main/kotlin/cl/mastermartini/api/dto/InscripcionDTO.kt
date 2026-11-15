package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Inscripcion
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime

data class InscripcionRequestDTO(
    @field:NotNull(message = "Falta el usuario")
    val usuarioId: Long? = null,

    @field:NotBlank(message = "Falta el evento")
    val eventoId: String = ""
)

data class InscripcionResponseDTO(
    val id: Long,
    val usuarioId: Long,
    val eventoId: String,
    val tituloEvento: String,
    val fecha: LocalDateTime
)

fun Inscripcion.aDTO() = InscripcionResponseDTO(
    id = id ?: 0,
    usuarioId = usuario?.id ?: 0,
    eventoId = evento?.id.orEmpty(),
    tituloEvento = evento?.titulo.orEmpty(),
    fecha = fecha
)
