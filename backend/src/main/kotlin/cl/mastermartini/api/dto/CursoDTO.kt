package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Curso
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size

// Agregar o editar un curso (admin). Los videos van en el orden en que se ven
data class CursoRequestDTO(
    @field:NotBlank(message = "Ingresa el título")
    @field:Size(max = 150, message = "Máximo 150 caracteres")
    val titulo: String = "",

    @field:NotBlank(message = "Elige una categoría")
    @field:Size(max = 60, message = "Máximo 60 caracteres")
    val categoria: String = "",

    @field:NotBlank(message = "Ingresa la descripción")
    @field:Size(max = 255, message = "Máximo 255 caracteres")
    val descripcion: String = "",

    @field:NotEmpty(message = "Elige al menos un video")
    val videoIds: List<String> = emptyList()
)

// Igual que el Curso de la app: solo los ids de sus videos, en orden
data class CursoResponseDTO(
    val id: String,
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val videoIds: List<String>
)

fun Curso.aDTO() = CursoResponseDTO(
    id = id,
    titulo = titulo,
    categoria = categoria,
    descripcion = descripcion,
    videoIds = videos.mapNotNull { it.video?.id }
)
