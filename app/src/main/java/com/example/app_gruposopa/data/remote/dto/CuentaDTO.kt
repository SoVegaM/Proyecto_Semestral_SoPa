package com.example.app_gruposopa.data.remote.dto

// Listas que manda el servidor: categorías y opciones del Perfil de negocio
data class CategoriaDTO(
    val id: Int,
    val nombre: String
)

data class OpcionesNegocioDTO(
    val tipos: List<String>,
    val tamanos: List<String>,
    val intereses: List<String>
)

// Mis guardados y vistos de cada cuenta (están en el servidor, no en el celular)
data class GuardadoDTO(
    val videoId: String,
    val nota: String,
    val fecha: String
)

data class VistoDTO(
    val videoId: String,
    val fecha: String
)

data class VideoUsuarioDTO(
    val videoId: String
)

data class NotaDTO(
    val nota: String
)
