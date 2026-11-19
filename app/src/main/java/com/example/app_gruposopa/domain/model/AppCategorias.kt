package com.example.app_gruposopa.domain.model

// Las categorías de los videos vienen del servidor (tabla categoria).
// Aquí solo queda la opción del filtro que no filtra nada, que es parte de la app
data class AppCategorias(
    val todas: String = "Todas"
)

val Categorias = AppCategorias()
