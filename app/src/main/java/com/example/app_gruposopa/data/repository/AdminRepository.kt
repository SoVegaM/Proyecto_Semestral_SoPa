package com.example.app_gruposopa.data.repository

import com.example.app_gruposopa.data.remote.ApiService
import com.example.app_gruposopa.data.remote.RetrofitInstance
import com.example.app_gruposopa.data.remote.dto.CursoDTO
import com.example.app_gruposopa.data.remote.dto.CursoRequestDTO
import com.example.app_gruposopa.data.remote.dto.EventoDTO
import com.example.app_gruposopa.data.remote.dto.EventoRequestDTO
import com.example.app_gruposopa.data.remote.dto.InscripcionDTO
import com.example.app_gruposopa.data.remote.dto.RolDTO
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.data.remote.dto.VideoDTO
import com.example.app_gruposopa.data.remote.dto.VideoRequestDTO
import retrofit2.HttpException
import retrofit2.Response

// Pantalla de Administración: agregar, editar y borrar en el servidor.
// Devuelve los DTO tal cual, porque los formularios necesitan todos los datos (ej: fecha y cupos del evento)
class AdminRepository(
    private val api: ApiService = RetrofitInstance.api
) {

    // Videos
    suspend fun obtenerVideos(): List<VideoDTO> = api.obtenerVideos()

    // Sin id se crea uno nuevo, con id se edita ese
    suspend fun guardarVideo(id: String?, video: VideoRequestDTO): VideoDTO =
        if (id == null) api.crearVideo(video) else api.editarVideo(id, video)

    suspend fun borrarVideo(id: String) = revisar(api.borrarVideo(id))

    // Cursos
    suspend fun obtenerCursos(): List<CursoDTO> = api.obtenerCursos()

    suspend fun guardarCurso(id: String?, curso: CursoRequestDTO): CursoDTO =
        if (id == null) api.crearCurso(curso) else api.editarCurso(id, curso)

    suspend fun borrarCurso(id: String) = revisar(api.borrarCurso(id))

    // Eventos
    suspend fun obtenerEventos(): List<EventoDTO> = api.obtenerEventos()

    suspend fun guardarEvento(id: String?, evento: EventoRequestDTO): EventoDTO =
        if (id == null) api.crearEvento(evento) else api.editarEvento(id, evento)

    suspend fun borrarEvento(id: String) = revisar(api.borrarEvento(id))

    suspend fun obtenerInscritos(eventoId: String): List<InscripcionDTO> = api.obtenerInscritos(eventoId)

    // Usuarios
    suspend fun obtenerUsuarios(): List<UsuarioDTO> = api.obtenerUsuarios()

    suspend fun cambiarRol(id: Long, rol: String): UsuarioDTO = api.cambiarRol(id, RolDTO(rol))

    suspend fun borrarUsuario(id: Long) = revisar(api.borrarUsuario(id))

    // Los DELETE responden 204 sin cuerpo, por eso se revisa a mano si salió bien
    private fun revisar(respuesta: Response<Unit>) {
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }
}
