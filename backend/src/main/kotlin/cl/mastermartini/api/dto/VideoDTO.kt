package cl.mastermartini.api.dto

import cl.mastermartini.api.model.TipoContenido
import cl.mastermartini.api.model.Video
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

// Agregar o editar un video (admin). El id lo pone el servidor
data class VideoRequestDTO(
    @field:NotBlank(message = "Ingresa el título")
    @field:Size(max = 150, message = "Máximo 150 caracteres")
    val titulo: String = "",

    // Si viene vacía se usa "Video con {producto}", como en el resto de los videos
    @field:Size(max = 255, message = "Máximo 255 caracteres")
    val descripcion: String? = null,

    @field:NotBlank(message = "Ingresa la duración")
    @field:Pattern(regexp = "^\\d{1,2}:[0-5]\\d$", message = "La duración va como m:ss, ej: 1:16")
    val duracion: String = "",

    @field:NotBlank(message = "Elige una categoría")
    @field:Size(max = 60, message = "Máximo 60 caracteres")
    val categoria: String = "",

    @field:NotBlank(message = "Ingresa el insumo")
    @field:Size(max = 100, message = "Máximo 100 caracteres")
    val producto: String = "",

    // La app saca el id del link que pega el admin. Los ids de YouTube tienen 11 caracteres
    @field:NotBlank(message = "Falta el video de YouTube")
    @field:Pattern(regexp = "^[A-Za-z0-9_-]{11}$", message = "El id de YouTube no es válido")
    val youtubeVideoId: String = "",

    @field:NotNull(message = "Elige si es receta o técnica")
    val tipo: TipoContenido? = null
)

data class VideoResponseDTO(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val duracion: String,
    val categoria: String,
    val producto: String,
    val youtubeVideoId: String,
    val tipo: TipoContenido
)

fun Video.aDTO() = VideoResponseDTO(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    duracion = duracion,
    categoria = categoria,
    producto = producto,
    youtubeVideoId = youtubeVideoId,
    tipo = tipo
)
