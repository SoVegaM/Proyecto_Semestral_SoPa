package com.example.app_gruposopa.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.local.PreferencesManager
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.CursoDTO
import com.example.app_gruposopa.data.remote.dto.EventoDTO
import com.example.app_gruposopa.data.remote.dto.InscripcionDTO
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.data.remote.dto.VideoDTO
import com.example.app_gruposopa.data.repository.AdminRepository
import com.example.app_gruposopa.data.repository.ContenidosRepository
import com.example.app_gruposopa.domain.model.EstadoCarga
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Pestañas de la pantalla de Administración
enum class PestanaAdmin(val titulo: String) {
    VIDEOS("Videos"), CURSOS("Cursos"), EVENTOS("Eventos"), USUARIOS("Usuarios")
}

// Administración - Trae las 4 listas del servidor y hace los borrados y cambios de rol.
// Agregar y editar lo hace el ViewModel de cada formulario
class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AdminRepository()
    private val preferencesManager = PreferencesManager(application)

    // Cuenta que ingresó: a ella misma no se le puede cambiar el rol ni borrar
    val miUsuarioId: StateFlow<Long?> = preferencesManager.usuarioId.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _pestana = MutableStateFlow(PestanaAdmin.VIDEOS)
    val pestana: StateFlow<PestanaAdmin> = _pestana.asStateFlow()

    private val _estado = MutableStateFlow<EstadoCarga>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga> = _estado.asStateFlow()

    private val _videos = MutableStateFlow<List<VideoDTO>>(emptyList())
    val videos: StateFlow<List<VideoDTO>> = _videos.asStateFlow()

    private val _cursos = MutableStateFlow<List<CursoDTO>>(emptyList())
    val cursos: StateFlow<List<CursoDTO>> = _cursos.asStateFlow()

    private val _eventos = MutableStateFlow<List<EventoDTO>>(emptyList())
    val eventos: StateFlow<List<EventoDTO>> = _eventos.asStateFlow()

    private val _usuarios = MutableStateFlow<List<UsuarioDTO>>(emptyList())
    val usuarios: StateFlow<List<UsuarioDTO>> = _usuarios.asStateFlow()

    // Aviso abajo de la pantalla, ej: "Video borrado" (null = no hay nada que mostrar)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    // Mientras se borra o cambia algo, para no tocar dos veces
    private val _procesando = MutableStateFlow(false)
    val procesando: StateFlow<Boolean> = _procesando.asStateFlow()

    // Inscritos del evento que se está mirando (null = diálogo cerrado)
    private val _inscritos = MutableStateFlow<List<InscripcionDTO>?>(null)
    val inscritos: StateFlow<List<InscripcionDTO>?> = _inscritos.asStateFlow()

    init {
        cargar()
    }

    fun cambiarPestana(nueva: PestanaAdmin) {
        _pestana.value = nueva
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            try {
                traerListas()
                _estado.value = EstadoCarga.Listo
            } catch (e: Exception) {
                _estado.value = EstadoCarga.Error(e.aErrorApi().mensaje)
            }
        }
    }

    // Lo llama la pantalla cuando un formulario se guardó bien
    fun cambioGuardado(texto: String) {
        _mensaje.value = texto
        recargar()
    }

    fun borrarVideo(video: VideoDTO) = ejecutar("Video borrado") { repository.borrarVideo(video.id) }

    fun borrarCurso(curso: CursoDTO) = ejecutar("Curso borrado") { repository.borrarCurso(curso.id) }

    fun borrarEvento(evento: EventoDTO) = ejecutar("Evento borrado") { repository.borrarEvento(evento.id) }

    fun borrarUsuario(usuario: UsuarioDTO) = ejecutar("Cuenta borrada") { repository.borrarUsuario(usuario.id) }

    fun cambiarRol(usuario: UsuarioDTO) {
        val nuevoRol = if (usuario.esAdmin) "CLIENTE" else "ADMIN"
        ejecutar("${usuario.nombre} ahora es $nuevoRol") { repository.cambiarRol(usuario.id, nuevoRol) }
    }

    fun verInscritos(evento: EventoDTO) {
        viewModelScope.launch {
            try {
                _inscritos.value = repository.obtenerInscritos(evento.id)
            } catch (e: Exception) {
                _mensaje.value = e.aErrorApi().mensaje
            }
        }
    }

    fun cerrarInscritos() {
        _inscritos.value = null
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    // Hace el pedido y, si salió bien, vuelve a traer las listas.
    // Si el servidor dice que no (ej: el último admin), se muestra su mensaje
    private fun ejecutar(textoListo: String, accion: suspend () -> Unit) {
        if (_procesando.value) return
        viewModelScope.launch {
            _procesando.value = true
            try {
                accion()
                _mensaje.value = textoListo
                recargar()
            } catch (e: Exception) {
                _mensaje.value = e.aErrorApi().mensaje
            } finally {
                _procesando.value = false
            }
        }
    }

    // Recarga sin la ruedita, así la lista no parpadea. También avisa a Inicio y Cursos
    private fun recargar() {
        viewModelScope.launch {
            try {
                traerListas()
            } catch (e: Exception) {
                _mensaje.value = e.aErrorApi().mensaje
            }
        }
        ContenidosRepository.instance.cargarCatalogo()
    }

    // Las 4 listas van al mismo tiempo
    private suspend fun traerListas() = coroutineScope {
        val videos = async { repository.obtenerVideos() }
        val cursos = async { repository.obtenerCursos() }
        val eventos = async { repository.obtenerEventos() }
        val usuarios = async { repository.obtenerUsuarios() }
        _videos.value = videos.await()
        _cursos.value = cursos.await()
        _eventos.value = eventos.await()
        _usuarios.value = usuarios.await()
    }
}
