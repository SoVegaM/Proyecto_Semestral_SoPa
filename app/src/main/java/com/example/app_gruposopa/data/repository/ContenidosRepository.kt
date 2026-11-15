package com.example.app_gruposopa.data.repository

import android.content.Context
import android.util.Log
import com.example.app_gruposopa.data.local.db.GuardadoEntity
import com.example.app_gruposopa.data.local.db.MasterMartiniDatabase
import com.example.app_gruposopa.data.local.db.VistoEntity
import com.example.app_gruposopa.data.remote.RetrofitInstance
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.aModelo
import com.example.app_gruposopa.domain.model.Categorias
import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.Curso
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.domain.model.TipoContenido
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Repositorio con los videos y cursos, que vienen del servidor.
// Los guardados, las notas y los vistos van en Room, en el celular
class ContenidosRepository {

    companion object {
        // Una sola instancia, así todas las pantallas ven los mismos datos
        val instance: ContenidosRepository by lazy { ContenidosRepository() }

        // Datos de ejemplo SOLO para los Previews de Android Studio, que no se conectan al servidor.
        // En la app los videos y cursos vienen de la API (tablas video y curso de MySQL)

        // Videos de técnica o usos de un insumo (el resto son recetas)
        // Tiene que ir antes de VIDEOS_EJEMPLO porque se usa al crearla
        private val IDS_TECNICAS = setOf("v03", "v04", "v05", "v11", "v12", "v13", "v22", "v25")

        private val VIDEOS_EJEMPLO: List<ContenidoMasterMartini> = listOf(
            crearVideo("v01", "Leche Asada", "Bravo Crem Azucarada", "1:16", Categorias.cremas, "-tH8LKMzGN0"),
            crearVideo("v02", "Mousse frutilla", "Bravo Crem Azucarada", "0:38", Categorias.cremas, "q9gFPtzzZe4"),
            crearVideo("v03", "¿Cómo utilizar la crema vegetal?", "Bravo Crem Azucarada", "0:43", Categorias.cremas, "3n-h0n7Ttks"),
            crearVideo("v04", "¿Cómo utilizar crema pastelera, merengue o crema chantilly EN POLVO?", "Delice", "1:01", Categorias.panaderia, "1U1twaw6bP0"),
            crearVideo("v05", "Calda Delicia: Usos", "Calda Delicia", "0:39", Categorias.panaderia, "KCYCWkBpxR4"),
            crearVideo("v06", "Frutti di mare", "Bravo Crem Cocina", "1:00", Categorias.cremas, "Mxy3SInyk8Y"),
            crearVideo("v07", "Gratín de Papas", "Bravo Crem Cocina", "0:52", Categorias.cremas, "UJAF5sEBgnA"),
            crearVideo("v08", "Crema de brócoli", "Bravo Crem Cocina", "1:01", Categorias.cremas, "y1mJISdxwm8"),
            crearVideo("v09", "Lomo strogonoff", "Bravo Crem Cocina", "1:01", Categorias.cremas, "Qwv-Uxbivqw"),
            crearVideo("v10", "Royale para quiches", "Bravo Crem Cocina", "1:08", Categorias.cremas, "7i2UkZ0AHMg"),
            crearVideo("v11", "Tips y Usos del Chocolate con Chef Lili Cañete", "Caravella", "8:18", Categorias.chocolates, "v_WinlHRQt0"),
            crearVideo("v12", "¡Qué fácil es con Chocolate Caravella!", "Caravella", "0:25", Categorias.chocolates, "C1HaDB9US_Y"),
            crearVideo("v13", "Caravella Nocciola", "Caravella Nocciola", "0:28", Categorias.chocolates, "lvL9R-g5LGw"),
            crearVideo("v14", "Torta Chocolate Avellana", "Caravella Deco", "1:17", Categorias.chocolates, "ZwOkabO177M"),
            crearVideo("v15", "Mousse chocolate blanco", "Chocolate Ariba", "1:02", Categorias.chocolates, "-8KFtkMyntY"),
            crearVideo("v16", "Helado Artesanal Frutos del Bosque", "Martini Gelato", "0:56", Categorias.gelateria, "R2N_oOG0xI8"),
            crearVideo("v17", "Helado Artesanal de Avellana", "Base Blanca Martini Gelato", "1:01", Categorias.gelateria, "KhhA9pAJZxA"),
            crearVideo("v18", "Café helado", "Base Vainilla Martini Gelato", "0:50", Categorias.gelateria, "mGTlgfD_x5Y"),
            crearVideo("v19", "Preparación sorbete detox", "Martini Gelato", "0:45", Categorias.gelateria, "4Zt0f_24fXY"),
            crearVideo("v20", "Masa hojaldre", "Master Export Hoja", "1:51", Categorias.panaderia, "1yv3Kb7KdEk"),
            crearVideo("v21", "Queque navideño", "Vita Bake", "1:21", Categorias.panaderia, "xoTHn4_-Fhs"),
            crearVideo("v22", "Master Shine: Usos", "Master Shine", "0:44", Categorias.panaderia, "OO4WLgcfB3E"),
            crearVideo("v23", "Fetuccini Setas", "Orasì Bio Organic", "0:55", Categorias.cremas, "9jJvCFPKSss"),
            crearVideo("v24", "Arroz con Leche", "Orasì Bio Organic", "0:38", Categorias.cremas, "K45qNIq85oA"),
            crearVideo("v25", "Orasì Barista: Usos", "Orasì Barista", "0:42", Categorias.cremas, "gjonIyJV9T0"),
            crearVideo("v26", "Pudín de chía", "Orasì Coco", "0:55", Categorias.cremas, "8n7kAGbS5uE"),
            crearVideo("v27", "Panna Cotta", "Orasì Barista", "1:00", Categorias.cremas, "CdSAJaKY1cY"),
            crearVideo("v28", "Crema de zapallo", "Orasì", "0:56", Categorias.cremas, "2J_Pj--qzjo"),
            crearVideo("v29", "Tarta de coco", "Orasì Coco", "1:07", Categorias.cremas, "vmC2JpTvrLM"),
            crearVideo("v30", "Pancake de Avena y Plátano con Chef Lili Cañete", "Orasì", "4:48", Categorias.cremas, "Dz20QKTeK5I")
        )

        // Cada curso agrupa videos por su id
        private val CURSOS_EJEMPLO: List<Curso> = listOf(
            Curso(
                id = "c1",
                titulo = "Pastelería y cremas",
                categoria = Categorias.cremas,
                descripcion = "Postres y preparaciones con cremas vegetales Bravo Crem y productos Delice.",
                videoIds = listOf("v01", "v02", "v03", "v04", "v05")
            ),
            Curso(
                id = "c2",
                titulo = "Cocina salada con Bravo Crem",
                categoria = Categorias.cremas,
                descripcion = "Recetas saladas con Bravo Crem Cocina: gratines, cremas y salsas.",
                videoIds = listOf("v06", "v07", "v08", "v09", "v10")
            ),
            Curso(
                id = "c3",
                titulo = "Chocolatería",
                categoria = Categorias.chocolates,
                descripcion = "Técnicas y recetas con las coberturas y chocolates Caravella y Ariba.",
                videoIds = listOf("v11", "v12", "v13", "v14", "v15")
            ),
            Curso(
                id = "c4",
                titulo = "Heladería artesanal",
                categoria = Categorias.gelateria,
                descripcion = "Helados y sorbetes artesanales con las bases Martini Gelato.",
                videoIds = listOf("v16", "v17", "v18", "v19")
            ),
            Curso(
                id = "c5",
                titulo = "Panadería y masas",
                categoria = Categorias.panaderia,
                descripcion = "Masas de hojaldre y productos de horneo.",
                videoIds = listOf("v20", "v21", "v22")
            ),
            Curso(
                id = "c6",
                titulo = "Recetas plant based con Orasì",
                categoria = Categorias.cremas,
                descripcion = "Recetas dulces y saladas con las bebidas vegetales Orasì.",
                videoIds = listOf("v23", "v24", "v25", "v26", "v27", "v28", "v29", "v30")
            )
        )

        private fun crearVideo(
            id: String,
            titulo: String,
            producto: String,
            duracion: String,
            categoria: String,
            youtubeVideoId: String
        ): ContenidoMasterMartini {
            return ContenidoMasterMartini(
                id = id,
                titulo = titulo,
                descripcion = "Video con $producto",
                duracion = duracion,
                categoria = categoria,
                producto = producto,
                youtubeVideoId = youtubeVideoId,
                tipo = if (id in IDS_TECNICAS) TipoContenido.TECNICA else TipoContenido.RECETA
            )
        }
    }

    private val api by lazy { RetrofitInstance.api }

    // Hasta que la app se conecta se usan los de ejemplo (así se ven los Previews)
    private val _videos = MutableStateFlow(VIDEOS_EJEMPLO)
    val videos: StateFlow<List<ContenidoMasterMartini>> = _videos.asStateFlow()

    private val _cursos = MutableStateFlow(CURSOS_EJEMPLO)
    val cursos: StateFlow<List<Curso>> = _cursos.asStateFlow()

    private val _estadoCatalogo = MutableStateFlow<EstadoCarga>(EstadoCarga.Listo)
    val estadoCatalogo: StateFlow<EstadoCarga> = _estadoCatalogo.asStateFlow()
    private var trabajoCarga: Job? = null

    private var db: MasterMartiniDatabase? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    // Las escrituras van de a una y en orden, así dos toques seguidos no se cruzan
    @OptIn(ExperimentalCoroutinesApi::class)
    private val escritura = Dispatchers.IO.limitedParallelism(1)

    // Ids de videos guardados
    private val _guardados = MutableStateFlow<Set<String>>(emptySet())
    val guardados: StateFlow<Set<String>> = _guardados.asStateFlow()

    // Los mismos ids, del más nuevo al más antiguo
    private val _guardadosRecientes = MutableStateFlow<List<String>>(emptyList())
    val guardadosRecientes: StateFlow<List<String>> = _guardadosRecientes.asStateFlow()

    // Nota que el usuario escribió en cada guardado
    private val _notas = MutableStateFlow<Map<String, String>>(emptyMap())
    val notas: StateFlow<Map<String, String>> = _notas.asStateFlow()

    // Ids de videos vistos
    private val _videosVistos = MutableStateFlow<Set<String>>(emptySet())
    val videosVistos: StateFlow<Set<String>> = _videosVistos.asStateFlow()

    // Último video que se reprodujo (para "Seguir viendo")
    private val _ultimoVisto = MutableStateFlow<String?>(null)
    val ultimoVisto: StateFlow<String?> = _ultimoVisto.asStateFlow()

    // Abre la base de datos Room y empieza a leer de ella. Se llama en MasterMartiniApp
    // (en los Previews no se llama, ahí todo queda en memoria)
    fun conectarAlmacenamiento(context: Context) {
        if (db != null) return
        val base = MasterMartiniDatabase.obtener(context)
        db = base
        // En la app de verdad no se muestran los de ejemplo: se piden al servidor
        _videos.value = emptyList()
        _cursos.value = emptyList()
        cargarCatalogo()
        scope.launch {
            launch {
                base.guardadoDao().observarTodos().collect { lista ->
                    _guardadosRecientes.value = lista.map { it.videoId }
                    _guardados.value = lista.map { it.videoId }.toSet()
                    _notas.value = lista.filter { it.nota.isNotBlank() }.associate { it.videoId to it.nota }
                }
            }
            launch {
                base.vistoDao().observarTodos().collect { lista ->
                    _videosVistos.value = lista.map { it.videoId }.toSet()
                    _ultimoVisto.value = lista.firstOrNull()?.videoId
                }
            }
        }
    }

    // Se actualiza primero la memoria (la pantalla responde al tiro) y después Room
    private fun enBaseDeDatos(accion: suspend (MasterMartiniDatabase) -> Unit) {
        val base = db ?: return
        scope.launch(escritura) {
            try {
                accion(base)
            } catch (e: Exception) {
                Log.w("ContenidosRepository", "No se pudo guardar en Room", e)
            }
        }
    }

    // Pide los videos y cursos al servidor. Se llama al abrir la app, al tocar Reintentar
    // y cuando el admin cambia algo. Si ya hay una carga en curso no parte otra
    fun cargarCatalogo() {
        if (trabajoCarga?.isActive == true) return
        trabajoCarga = scope.launch {
            _estadoCatalogo.value = EstadoCarga.Cargando
            try {
                // Los dos pedidos van al mismo tiempo
                val videos = async { api.obtenerVideos() }
                val cursos = async { api.obtenerCursos() }
                // Primero los videos: los cursos los buscan por id
                _videos.value = videos.await().map { it.aModelo() }
                _cursos.value = cursos.await().map { it.aModelo() }
                _estadoCatalogo.value = EstadoCarga.Listo
            } catch (e: Exception) {
                Log.w("ContenidosRepository", "No se pudo cargar el catálogo", e)
                // Si ya había datos se siguen mostrando, solo cambia el estado
                _estadoCatalogo.value = EstadoCarga.Error(e.aErrorApi().mensaje)
            }
        }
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

    fun toggleGuardado(videoId: String) {
        if (esGuardado(videoId)) quitarGuardado(videoId) else guardar(videoId)
    }

    private fun guardar(videoId: String) {
        _guardados.update { it + videoId }
        _guardadosRecientes.update { listOf(videoId) + (it - videoId) }
        enBaseDeDatos { it.guardadoDao().insertar(GuardadoEntity(videoId, System.currentTimeMillis())) }
    }

    private fun quitarGuardado(videoId: String) {
        _guardados.update { it - videoId }
        _guardadosRecientes.update { it - videoId }
        _notas.update { it - videoId }
        enBaseDeDatos { it.guardadoDao().eliminar(videoId) }
    }

    fun actualizarNota(videoId: String, nota: String) {
        val limpia = nota.trim()
        _notas.update { if (limpia.isEmpty()) it - videoId else it + (videoId to limpia) }
        enBaseDeDatos { it.guardadoDao().actualizarNota(videoId, limpia) }
    }

    fun esGuardado(videoId: String): Boolean {
        return _guardados.value.contains(videoId)
    }

    fun marcarComoVisto(videoId: String) {
        _videosVistos.update { it + videoId }
        _ultimoVisto.value = videoId
        enBaseDeDatos { it.vistoDao().registrar(VistoEntity(videoId, System.currentTimeMillis())) }
    }

    fun obtenerCursoPorVideoId(videoId: String): Curso? {
        return _cursos.value.find { it.videoIds.contains(videoId) }
    }
}
