package com.example.app_gruposopa.data.repository

import android.content.Context
import android.util.Log
import com.example.app_gruposopa.data.local.PreferencesManager
import com.example.app_gruposopa.data.remote.ApiService
import com.example.app_gruposopa.data.remote.RetrofitInstance
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.NotaDTO
import com.example.app_gruposopa.data.remote.dto.VideoUsuarioDTO
import com.example.app_gruposopa.data.remote.dto.aModelo
import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.Curso
import com.example.app_gruposopa.domain.model.EstadoCarga
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

// Todo lo que muestra la app viene del servidor:
// videos, cursos y categorías, y también los guardados, notas y vistos de la cuenta que ingresó
class ContenidosRepository(
    private val apiPrueba: ApiService? = null
) {

    companion object {
        // Una sola instancia, así todas las pantallas ven los mismos datos
        val instance: ContenidosRepository by lazy { ContenidosRepository() }

        private const val SIN_SESION = "Ingresa con tu cuenta para guardar videos"
    }

    // En las pruebas se puede pasar una API falsa
    private val api: ApiService by lazy { apiPrueba ?: RetrofitInstance.api }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _videos = MutableStateFlow<List<ContenidoMasterMartini>>(emptyList())
    val videos: StateFlow<List<ContenidoMasterMartini>> = _videos.asStateFlow()

    private val _cursos = MutableStateFlow<List<Curso>>(emptyList())
    val cursos: StateFlow<List<Curso>> = _cursos.asStateFlow()

    // Categorías en el orden que viene del servidor
    private val _categorias = MutableStateFlow<List<String>>(emptyList())
    val categorias: StateFlow<List<String>> = _categorias.asStateFlow()

    private val _estadoCatalogo = MutableStateFlow<EstadoCarga>(EstadoCarga.Listo)
    val estadoCatalogo: StateFlow<EstadoCarga> = _estadoCatalogo.asStateFlow()
    private var trabajoCarga: Job? = null

    // Cuenta que ingresó (la saca de DataStore). null = nadie
    private var usuarioId: Long? = null

    // Ids de videos guardados, del más nuevo al más antiguo
    private val _guardadosRecientes = MutableStateFlow<List<String>>(emptyList())
    val guardadosRecientes: StateFlow<List<String>> = _guardadosRecientes.asStateFlow()

    private val _guardados = MutableStateFlow<Set<String>>(emptySet())
    val guardados: StateFlow<Set<String>> = _guardados.asStateFlow()

    // Nota que escribió la cuenta en cada guardado
    private val _notas = MutableStateFlow<Map<String, String>>(emptyMap())
    val notas: StateFlow<Map<String, String>> = _notas.asStateFlow()

    private val _videosVistos = MutableStateFlow<Set<String>>(emptySet())
    val videosVistos: StateFlow<Set<String>> = _videosVistos.asStateFlow()

    // Último video que se reprodujo (para "Seguir viendo")
    private val _ultimoVisto = MutableStateFlow<String?>(null)
    val ultimoVisto: StateFlow<String?> = _ultimoVisto.asStateFlow()

    // Se llama en MasterMartiniApp: pide el catálogo y, cada vez que cambia
    // la cuenta que ingresó, trae sus guardados y vistos (o los borra al cerrar sesión)
    fun iniciar(context: Context) {
        cargarCatalogo()
        scope.launch {
            PreferencesManager(context).usuarioId.distinctUntilChanged().collect { id ->
                usuarioId = id
                // Retrofit la manda en cada pedido (encabezado X-Usuario-Id)
                RetrofitInstance.usuarioId = id
                if (id != null) cargarDatosDeUsuario(id) else limpiarDatosDeUsuario()
            }
        }
    }

    // Pide videos, cursos y categorías, y los guardados y vistos de la cuenta. Se llama al abrir la app,
    // al entrar a Inicio, Cursos, Detalle o Guardados, al tocar Reintentar y cuando el admin cambia algo.
    // Si ya hay una carga en curso no parte otra
    fun cargarCatalogo() {
        if (trabajoCarga?.isActive == true) return
        trabajoCarga = scope.launch {
            _estadoCatalogo.value = EstadoCarga.Cargando
            try {
                // Los tres pedidos van al mismo tiempo. coroutineScope hace que, si uno falla,
                // el error llegue al catch y no cierre la app (ej: servidor apagado)
                coroutineScope {
                    val videos = async { api.obtenerVideos() }
                    val cursos = async { api.obtenerCursos() }
                    val categorias = async { api.obtenerCategorias() }
                    // Primero los videos: los cursos los buscan por id
                    _videos.value = videos.await().map { it.aModelo() }
                    _cursos.value = cursos.await().map { it.aModelo() }
                    _categorias.value = categorias.await().map { it.nombre }
                }
                usuarioId?.let { cargarDatosDeUsuario(it) }
                _estadoCatalogo.value = EstadoCarga.Listo
            } catch (e: Exception) {
                Log.w("ContenidosRepository", "No se pudo cargar el catálogo", e)
                // Sin servidor no se muestra nada: se borra lo que había en memoria
                // y las pantallas muestran el error con el botón Reintentar
                _videos.value = emptyList()
                _cursos.value = emptyList()
                _categorias.value = emptyList()
                limpiarDatosDeUsuario()
                _estadoCatalogo.value = EstadoCarga.Error(e.aErrorApi().mensaje)
            }
        }
    }

    private suspend fun cargarDatosDeUsuario(id: Long) {
        try {
            coroutineScope {
                val guardados = async { api.obtenerGuardados(id) }
                val vistos = async { api.obtenerVistos(id) }
                val listaGuardados = guardados.await()
                _guardadosRecientes.value = listaGuardados.map { it.videoId }
                _guardados.value = listaGuardados.map { it.videoId }.toSet()
                _notas.value = listaGuardados.filter { it.nota.isNotBlank() }.associate { it.videoId to it.nota }
                val listaVistos = vistos.await()
                _videosVistos.value = listaVistos.map { it.videoId }.toSet()
                _ultimoVisto.value = listaVistos.firstOrNull()?.videoId
            }
        } catch (e: Exception) {
            Log.w("ContenidosRepository", "No se pudieron cargar los guardados y vistos", e)
        }
    }

    private fun limpiarDatosDeUsuario() {
        _guardadosRecientes.value = emptyList()
        _guardados.value = emptySet()
        _notas.value = emptyMap()
        _videosVistos.value = emptySet()
        _ultimoVisto.value = null
    }

    fun obtenerVideos(): List<ContenidoMasterMartini> = _videos.value

    fun obtenerVideoPorId(id: String): ContenidoMasterMartini? {
        return _videos.value.find { it.id == id }
    }

    fun obtenerCursos(): List<Curso> = _cursos.value

    fun obtenerVideosPorIds(ids: List<String>): List<ContenidoMasterMartini> {
        val map = _videos.value.associateBy { it.id }
        return ids.mapNotNull { map[it] }
    }

    fun obtenerCursoPorVideoId(videoId: String): Curso? {
        return _cursos.value.find { it.videoIds.contains(videoId) }
    }

    fun esGuardado(videoId: String): Boolean {
        return _guardados.value.contains(videoId)
    }

    // Estas funciones esperan la respuesta del servidor y recién ahí cambian lo que se ve.
    // Si algo falla lanzan la excepción y el ViewModel muestra el mensaje

    suspend fun guardar(videoId: String) {
        api.guardar(usuarioActual(), VideoUsuarioDTO(videoId))
        _guardados.update { it + videoId }
        _guardadosRecientes.update { listOf(videoId) + (it - videoId) }
    }

    suspend fun quitarGuardado(videoId: String) {
        val respuesta = api.quitarGuardado(usuarioActual(), videoId)
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        _guardados.update { it - videoId }
        _guardadosRecientes.update { it - videoId }
        _notas.update { it - videoId }
    }

    suspend fun actualizarNota(videoId: String, nota: String) {
        val limpia = nota.trim()
        api.editarNota(usuarioActual(), videoId, NotaDTO(limpia))
        _notas.update { if (limpia.isEmpty()) it - videoId else it + (videoId to limpia) }
    }

    // Se llama cuando el video parte. Si falla no se avisa: es solo para el progreso
    fun marcarComoVisto(videoId: String) {
        val id = usuarioId ?: return
        scope.launch {
            try {
                api.marcarVisto(id, VideoUsuarioDTO(videoId))
                _videosVistos.update { it + videoId }
                _ultimoVisto.value = videoId
            } catch (e: Exception) {
                Log.w("ContenidosRepository", "No se pudo marcar como visto", e)
            }
        }
    }

    private fun usuarioActual(): Long = usuarioId ?: throw IllegalStateException(SIN_SESION)
}
