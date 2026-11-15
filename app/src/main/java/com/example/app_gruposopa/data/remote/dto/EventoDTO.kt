package com.example.app_gruposopa.data.remote.dto

import com.example.app_gruposopa.domain.model.Evento

// La fecha llega como texto "2026-12-15"
data class EventoDTO(
    val id: String,
    val titulo: String,
    val detalle: String,
    val fecha: String,
    val cupos: Int,
    val cuposDisponibles: Int
)

fun EventoDTO.aModelo() = Evento(
    id = id,
    titulo = titulo,
    detalle = detalle,
    cuposDisponibles = cuposDisponibles
)

// Agregar o editar un evento (admin). La fecha va como "2026-12-15"
data class EventoRequestDTO(
    val titulo: String,
    val detalle: String,
    val fecha: String,
    val cupos: Int
)

data class InscripcionDTO(
    val id: Long,
    val usuarioId: Long,
    val nombreUsuario: String,
    val correoUsuario: String,
    val eventoId: String,
    val tituloEvento: String,
    val fecha: String
)

data class InscripcionRequestDTO(
    val usuarioId: Long,
    val eventoId: String
)
