package com.example.app_gruposopa.data.remote

import com.example.app_gruposopa.data.remote.dto.CategoriaDTO
import com.example.app_gruposopa.data.remote.dto.CursoDTO
import com.example.app_gruposopa.data.remote.dto.GuardadoDTO
import com.example.app_gruposopa.data.remote.dto.NotaDTO
import com.example.app_gruposopa.data.remote.dto.OpcionesNegocioDTO
import com.example.app_gruposopa.data.remote.dto.VideoUsuarioDTO
import com.example.app_gruposopa.data.remote.dto.VistoDTO
import com.example.app_gruposopa.data.remote.dto.CursoRequestDTO
import com.example.app_gruposopa.data.remote.dto.EventoDTO
import com.example.app_gruposopa.data.remote.dto.EventoRequestDTO
import com.example.app_gruposopa.data.remote.dto.InscripcionDTO
import com.example.app_gruposopa.data.remote.dto.InscripcionRequestDTO
import com.example.app_gruposopa.data.remote.dto.LoginDTO
import com.example.app_gruposopa.data.remote.dto.PerfilDTO
import com.example.app_gruposopa.data.remote.dto.RegistroDTO
import com.example.app_gruposopa.data.remote.dto.RolDTO
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.data.remote.dto.VideoDTO
import com.example.app_gruposopa.data.remote.dto.VideoRequestDTO
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoints de la API Master Martini. Retrofit escribe el código que hace cada petición.
// Los DELETE devuelven Response<Unit> porque el servidor responde 204, sin cuerpo
interface ApiService {

    // Videos
    @GET("api/v1/videos")
    suspend fun obtenerVideos(
        @Query("categoria") categoria: String? = null,
        @Query("q") texto: String? = null
    ): List<VideoDTO>

    @GET("api/v1/videos/{id}")
    suspend fun obtenerVideo(@Path("id") id: String): VideoDTO

    @POST("api/v1/videos")
    suspend fun crearVideo(@Body video: VideoRequestDTO): VideoDTO

    @PUT("api/v1/videos/{id}")
    suspend fun editarVideo(@Path("id") id: String, @Body video: VideoRequestDTO): VideoDTO

    @DELETE("api/v1/videos/{id}")
    suspend fun borrarVideo(@Path("id") id: String): Response<Unit>

    // Cursos
    @GET("api/v1/cursos")
    suspend fun obtenerCursos(): List<CursoDTO>

    @POST("api/v1/cursos")
    suspend fun crearCurso(@Body curso: CursoRequestDTO): CursoDTO

    @PUT("api/v1/cursos/{id}")
    suspend fun editarCurso(@Path("id") id: String, @Body curso: CursoRequestDTO): CursoDTO

    @DELETE("api/v1/cursos/{id}")
    suspend fun borrarCurso(@Path("id") id: String): Response<Unit>

    // Eventos
    @GET("api/v1/eventos")
    suspend fun obtenerEventos(): List<EventoDTO>

    @POST("api/v1/eventos")
    suspend fun crearEvento(@Body evento: EventoRequestDTO): EventoDTO

    @PUT("api/v1/eventos/{id}")
    suspend fun editarEvento(@Path("id") id: String, @Body evento: EventoRequestDTO): EventoDTO

    @DELETE("api/v1/eventos/{id}")
    suspend fun borrarEvento(@Path("id") id: String): Response<Unit>

    @GET("api/v1/eventos/{id}/inscripciones")
    suspend fun obtenerInscritos(@Path("id") eventoId: String): List<InscripcionDTO>

    // Usuarios
    @POST("api/v1/usuarios")
    suspend fun registrar(@Body datos: RegistroDTO): UsuarioDTO

    @POST("api/v1/usuarios/login")
    suspend fun ingresar(@Body datos: LoginDTO): UsuarioDTO

    @GET("api/v1/usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Long): UsuarioDTO

    @PUT("api/v1/usuarios/{id}")
    suspend fun editarPerfil(@Path("id") id: Long, @Body perfil: PerfilDTO): UsuarioDTO

    @GET("api/v1/usuarios")
    suspend fun obtenerUsuarios(): List<UsuarioDTO>

    @PUT("api/v1/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Long, @Body rol: RolDTO): UsuarioDTO

    @DELETE("api/v1/usuarios/{id}")
    suspend fun borrarUsuario(@Path("id") id: Long): Response<Unit>

    // Listas: categorías y opciones del Perfil de negocio
    @GET("api/v1/categorias")
    suspend fun obtenerCategorias(): List<CategoriaDTO>

    @GET("api/v1/opciones-negocio")
    suspend fun obtenerOpcionesNegocio(): OpcionesNegocioDTO

    // Mis guardados y vistos de cada cuenta
    @GET("api/v1/usuarios/{id}/guardados")
    suspend fun obtenerGuardados(@Path("id") usuarioId: Long): List<GuardadoDTO>

    @POST("api/v1/usuarios/{id}/guardados")
    suspend fun guardar(@Path("id") usuarioId: Long, @Body video: VideoUsuarioDTO): GuardadoDTO

    @PUT("api/v1/usuarios/{id}/guardados/{videoId}")
    suspend fun editarNota(
        @Path("id") usuarioId: Long,
        @Path("videoId") videoId: String,
        @Body nota: NotaDTO
    ): GuardadoDTO

    @DELETE("api/v1/usuarios/{id}/guardados/{videoId}")
    suspend fun quitarGuardado(@Path("id") usuarioId: Long, @Path("videoId") videoId: String): Response<Unit>

    @GET("api/v1/usuarios/{id}/vistos")
    suspend fun obtenerVistos(@Path("id") usuarioId: Long): List<VistoDTO>

    @POST("api/v1/usuarios/{id}/vistos")
    suspend fun marcarVisto(@Path("id") usuarioId: Long, @Body video: VideoUsuarioDTO): VistoDTO

    // Inscripciones
    @GET("api/v1/usuarios/{id}/inscripciones")
    suspend fun obtenerInscripciones(@Path("id") usuarioId: Long): List<InscripcionDTO>

    @POST("api/v1/inscripciones")
    suspend fun inscribir(@Body datos: InscripcionRequestDTO): InscripcionDTO

    @DELETE("api/v1/inscripciones/{id}")
    suspend fun cancelarInscripcion(@Path("id") id: Long): Response<Unit>
}
