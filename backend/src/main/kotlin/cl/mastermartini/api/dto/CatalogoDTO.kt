package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Categoria

data class CategoriaResponseDTO(
    val id: Int,
    val nombre: String
)

fun Categoria.aDTO() = CategoriaResponseDTO(id = id ?: 0, nombre = nombre)

// Las tres preguntas del Perfil de negocio, cada una con sus opciones en orden
data class OpcionesNegocioResponseDTO(
    val tipos: List<String>,
    val tamanos: List<String>,
    val intereses: List<String>
)
