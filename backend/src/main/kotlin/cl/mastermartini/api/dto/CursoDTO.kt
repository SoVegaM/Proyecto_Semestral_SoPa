package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Curso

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
