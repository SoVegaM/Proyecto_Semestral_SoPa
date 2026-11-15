package com.example.app_gruposopa.data.remote.dto

import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.Curso
import com.example.app_gruposopa.domain.model.TipoContenido

// Lo que manda y recibe el servidor para videos y cursos.
// Se pasan a los modelos de la app (aModelo) para que las pantallas no cambien

data class VideoDTO(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val duracion: String,
    val categoria: String,
    val producto: String,
    val youtubeVideoId: String,
    val tipo: String
)

fun VideoDTO.aModelo() = ContenidoMasterMartini(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    duracion = duracion,
    categoria = categoria,
    producto = producto,
    youtubeVideoId = youtubeVideoId,
    // Si llega algo raro queda como receta, para que la app no se caiga
    tipo = TipoContenido.entries.find { it.name == tipo } ?: TipoContenido.RECETA
)

// Agregar o editar un video (admin). El id lo pone el servidor
data class VideoRequestDTO(
    val titulo: String,
    val descripcion: String?,
    val duracion: String,
    val categoria: String,
    val producto: String,
    val youtubeVideoId: String,
    val tipo: String
)

data class CursoDTO(
    val id: String,
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val videoIds: List<String>
)

fun CursoDTO.aModelo() = Curso(
    id = id,
    titulo = titulo,
    categoria = categoria,
    descripcion = descripcion,
    videoIds = videoIds
)

// Agregar o editar un curso (admin). Los videos van en el orden en que se ven
data class CursoRequestDTO(
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val videoIds: List<String>
)
