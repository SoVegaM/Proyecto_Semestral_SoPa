package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Guardado
import cl.mastermartini.api.model.Visto
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

// Guardar un video o marcarlo como visto
data class VideoUsuarioRequestDTO(
    @field:NotBlank(message = "Falta el video")
    val videoId: String = ""
)

// La nota se puede dejar vacía para borrarla
data class NotaRequestDTO(
    @field:Size(max = 200, message = "La nota puede tener hasta 200 caracteres")
    val nota: String = ""
)

data class GuardadoResponseDTO(
    val videoId: String,
    val nota: String,
    val fecha: LocalDateTime
)

fun Guardado.aDTO() = GuardadoResponseDTO(
    videoId = video?.id.orEmpty(),
    nota = nota,
    fecha = fecha
)

data class VistoResponseDTO(
    val videoId: String,
    val fecha: LocalDateTime
)

fun Visto.aDTO() = VistoResponseDTO(
    videoId = video?.id.orEmpty(),
    fecha = fecha
)
