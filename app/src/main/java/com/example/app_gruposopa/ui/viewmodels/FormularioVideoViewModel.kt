package com.example.app_gruposopa.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.VideoDTO
import com.example.app_gruposopa.data.remote.dto.VideoRequestDTO
import com.example.app_gruposopa.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Lo que hay escrito en el formulario. Los errores usan el mismo nombre de campo
// que el servidor, así su respuesta se pone directo debajo de cada campo
data class FormularioVideo(
    val id: String? = null, // null = video nuevo
    val link: String = "",
    val titulo: String = "",
    val producto: String = "",
    val descripcion: String = "",
    val categoria: String = "",
    val tipo: String = "RECETA",
    val duracion: String = "",
    val errores: Map<String, String> = emptyMap()
) {
    // Id de YouTube sacado del link (null si el link no sirve)
    val youtubeId: String? get() = extraerIdYoutube(link)
}

// Saca el id de 11 caracteres de un link de YouTube. Sirve con
// youtube.com/watch?v=, youtu.be/, /shorts/, /embed/ y también con el id solo
fun extraerIdYoutube(texto: String): String? {
    val limpio = texto.trim()
    val soloId = Regex("^[A-Za-z0-9_-]{11}$")
    if (soloId.matches(limpio)) return limpio
    // Sin importar mayúsculas: el teclado a veces cambia "youtube" por "YouTube".
    // (?![A-Za-z0-9_-]) revisa que después del id no siga otra letra: con 12 se tomaban
    // las primeras 11 y se guardaba otro video sin avisar
    val enLink = Regex(
        "(?:youtube\\.com/(?:watch\\?(?:.*&)?v=|shorts/|embed/|live/)|youtu\\.be/)([A-Za-z0-9_-]{11})(?![A-Za-z0-9_-])",
        RegexOption.IGNORE_CASE
    )
    return enLink.find(limpio)?.groupValues?.get(1)
}

// Administración - Agregar o editar un video. Valida cada campo al escribir y todos al guardar
class FormularioVideoViewModel(
    private val repository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _formulario = MutableStateFlow(FormularioVideo())
    val formulario: StateFlow<FormularioVideo> = _formulario.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // Mensaje del servidor si no se pudo guardar (null = no se ve)
    private val _errorServidor = MutableStateFlow<String?>(null)
    val errorServidor: StateFlow<String?> = _errorServidor.asStateFlow()

    // Texto para avisar que se guardó. La pantalla cierra el formulario y llama a guardadoAtendido()
    private val _guardado = MutableStateFlow<String?>(null)
    val guardado: StateFlow<String?> = _guardado.asStateFlow()

    // Se llama cada vez que se abre el formulario: vacío para agregar o con los datos para editar.
    // Si no, quedaría lo del video anterior
    fun abrir(video: VideoDTO?) {
        _formulario.value = if (video == null) FormularioVideo() else FormularioVideo(
            id = video.id,
            link = "https://youtu.be/${video.youtubeVideoId}",
            titulo = video.titulo,
            producto = video.producto,
            descripcion = video.descripcion,
            categoria = video.categoria,
            tipo = video.tipo,
            duracion = video.duracion
        )
        _errorServidor.value = null
        _guardado.value = null
    }

    fun onLinkChange(nuevo: String) = cambiar("youtubeVideoId") { it.copy(link = nuevo) }
    fun onTituloChange(nuevo: String) = cambiar("titulo") { it.copy(titulo = nuevo) }
    fun onProductoChange(nuevo: String) = cambiar("producto") { it.copy(producto = nuevo) }
    fun onDescripcionChange(nueva: String) = cambiar("descripcion") { it.copy(descripcion = nueva) }
    fun onCategoriaChange(nueva: String) = cambiar("categoria") { it.copy(categoria = nueva) }
    fun onTipoChange(nuevo: String) = cambiar("tipo") { it.copy(tipo = nuevo) }
    fun onDuracionChange(nueva: String) = cambiar("duracion") { it.copy(duracion = nueva) }

    fun guardar() {
        if (_cargando.value) return
        val datos = _formulario.value
        val errores = validar(datos)
        _formulario.value = datos.copy(errores = errores)
        if (errores.isNotEmpty()) return

        viewModelScope.launch {
            _cargando.value = true
            _errorServidor.value = null
            try {
                val pedido = VideoRequestDTO(
                    titulo = datos.titulo.trim(),
                    descripcion = datos.descripcion.trim().ifEmpty { null },
                    duracion = datos.duracion.trim(),
                    categoria = datos.categoria,
                    producto = datos.producto.trim(),
                    youtubeVideoId = datos.youtubeId.orEmpty(),
                    tipo = datos.tipo
                )
                repository.guardarVideo(datos.id, pedido)
                _guardado.value = if (datos.id == null) "Video agregado" else "Video actualizado"
            } catch (e: Exception) {
                val error = e.aErrorApi()
                // Si el servidor rechazó algún campo, el error va debajo de ese campo
                _formulario.update { it.copy(errores = it.errores + error.campos) }
                _errorServidor.value = error.mensaje
            } finally {
                _cargando.value = false
            }
        }
    }

    fun guardadoAtendido() {
        _guardado.value = null
    }

    // Cambia un campo y revisa solo ese
    private fun cambiar(campo: String, cambio: (FormularioVideo) -> FormularioVideo) {
        val nuevo = cambio(_formulario.value)
        val error = validar(nuevo)[campo]
        val errores = if (error == null) nuevo.errores - campo else nuevo.errores + (campo to error)
        _formulario.value = nuevo.copy(errores = errores)
        _errorServidor.value = null
    }

    // Las mismas reglas que el servidor, así se avisa antes de enviar
    private fun validar(datos: FormularioVideo): Map<String, String> = buildMap {
        when {
            datos.link.isBlank() -> put("youtubeVideoId", "Pega el link del video de YouTube")
            datos.youtubeId == null -> put("youtubeVideoId", "No es un link de YouTube válido")
        }
        when {
            datos.titulo.isBlank() -> put("titulo", "Ingresa el título")
            datos.titulo.trim().length > 150 -> put("titulo", "Máximo 150 caracteres")
        }
        when {
            datos.producto.isBlank() -> put("producto", "Ingresa el insumo")
            datos.producto.trim().length > 100 -> put("producto", "Máximo 100 caracteres")
        }
        if (datos.descripcion.trim().length > 255) put("descripcion", "Máximo 255 caracteres")
        if (datos.categoria.isBlank()) put("categoria", "Elige una categoría")
        when {
            datos.duracion.isBlank() -> put("duracion", "Ingresa la duración")
            !Regex("^\\d{1,2}:[0-5]\\d$").matches(datos.duracion.trim()) ->
                put("duracion", "La duración va como m:ss, ej: 1:16")
            datos.duracion.trim().split(":").all { it.toInt() == 0 } ->
                put("duracion", "La duración no puede ser 0:00")
        }
    }
}
