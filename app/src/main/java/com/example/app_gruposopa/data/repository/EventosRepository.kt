package com.example.app_gruposopa.data.repository

import com.example.app_gruposopa.data.remote.ApiService
import com.example.app_gruposopa.data.remote.RetrofitInstance
import com.example.app_gruposopa.data.remote.dto.InscripcionDTO
import com.example.app_gruposopa.data.remote.dto.InscripcionRequestDTO
import com.example.app_gruposopa.data.remote.dto.aModelo
import com.example.app_gruposopa.domain.model.Evento
import retrofit2.HttpException

// Eventos e inscripciones en el servidor. Si algo falla lanza la excepción de Retrofit
class EventosRepository(
    private val api: ApiService = RetrofitInstance.api
) {

    suspend fun obtenerEventos(): List<Evento> = api.obtenerEventos().map { it.aModelo() }

    suspend fun obtenerInscripciones(usuarioId: Long): List<InscripcionDTO> =
        api.obtenerInscripciones(usuarioId)

    suspend fun inscribir(usuarioId: Long, eventoId: String): InscripcionDTO =
        api.inscribir(InscripcionRequestDTO(usuarioId = usuarioId, eventoId = eventoId))

    // El DELETE responde 204 sin cuerpo, por eso se revisa a mano si salió bien
    suspend fun cancelar(inscripcionId: Long) {
        val respuesta = api.cancelarInscripcion(inscripcionId)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
