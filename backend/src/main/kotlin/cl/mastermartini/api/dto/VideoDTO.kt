package cl.mastermartini.api.dto

import cl.mastermartini.api.model.TipoContenido
import cl.mastermartini.api.model.Video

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
