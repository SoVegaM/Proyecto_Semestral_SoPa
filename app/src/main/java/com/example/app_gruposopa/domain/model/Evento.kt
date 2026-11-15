package com.example.app_gruposopa.domain.model

// Taller o demostración a la que el usuario se puede inscribir.
// Los eventos vienen del servidor (tabla evento de MySQL)
data class Evento(
    val id: String,
    val titulo: String,
    val detalle: String,
    val cuposDisponibles: Int = 0
)
