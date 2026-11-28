package com.example.app_gruposopa.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.CursoDTO
import com.example.app_gruposopa.data.remote.dto.CursoRequestDTO
import com.example.app_gruposopa.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormularioCurso(
    val id: String? = null, // null = curso nuevo
    val titulo: String = "",
    val categoria: String = "",
    val descripcion: String = "",
    // Ids de los videos en el orden en que se ven
    val videoIds: List<String> = emptyList(),
    val errores: Map<String, String> = emptyMap()
)

// Administración - Agregar o editar un curso y elegir sus videos en orden
class FormularioCursoViewModel(
    private val repository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _formulario = MutableStateFlow(FormularioCurso())
    val formulario: StateFlow<FormularioCurso> = _formulario.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _errorServidor = MutableStateFlow<String?>(null)
    val errorServidor: StateFlow<String?> = _errorServidor.asStateFlow()

    private val _guardado = MutableStateFlow<String?>(null)
    val guardado: StateFlow<String?> = _guardado.asStateFlow()

    fun abrir(curso: CursoDTO?) {
        _formulario.value = if (curso == null) FormularioCurso() else FormularioCurso(
            id = curso.id,
            titulo = curso.titulo,
            categoria = curso.categoria,
            descripcion = curso.descripcion,
            videoIds = curso.videoIds
        )
        _errorServidor.value = null
        _guardado.value = null
    }

    fun onTituloChange(nuevo: String) = cambiar("titulo") { it.copy(titulo = nuevo) }
    fun onCategoriaChange(nueva: String) = cambiar("categoria") { it.copy(categoria = nueva) }
    fun onDescripcionChange(nueva: String) = cambiar("descripcion") { it.copy(descripcion = nueva) }

    // Si el video ya está en el curso lo saca, si no lo agrega al final
    fun alternarVideo(videoId: String) = cambiar("videoIds") {
        val lista = if (videoId in it.videoIds) it.videoIds - videoId else it.videoIds + videoId
        it.copy(videoIds = lista)
    }

    // Mueve el video un lugar (-1 = sube, 1 = baja)
    fun moverVideo(videoId: String, direccion: Int) = cambiar("videoIds") {
        val lista = it.videoIds.toMutableList()
        val desde = lista.indexOf(videoId)
        val hasta = desde + direccion
        if (desde < 0 || hasta !in lista.indices) return@cambiar it
        lista.removeAt(desde)
        lista.add(hasta, videoId)
        it.copy(videoIds = lista)
    }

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
                val pedido = CursoRequestDTO(
                    titulo = datos.titulo.trim(),
                    categoria = datos.categoria,
                    descripcion = datos.descripcion.trim(),
                    videoIds = datos.videoIds
                )
                repository.guardarCurso(datos.id, pedido)
                _guardado.value = if (datos.id == null) "Curso agregado" else "Curso actualizado"
            } catch (e: Exception) {
                val error = e.aErrorApi()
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

    private fun cambiar(campo: String, cambio: (FormularioCurso) -> FormularioCurso) {
        val nuevo = cambio(_formulario.value)
        val error = validar(nuevo)[campo]
        val errores = if (error == null) nuevo.errores - campo else nuevo.errores + (campo to error)
        _formulario.value = nuevo.copy(errores = errores)
        _errorServidor.value = null
    }

    private fun validar(datos: FormularioCurso): Map<String, String> = buildMap {
        when {
            datos.titulo.isBlank() -> put("titulo", "Ingresa el título")
            datos.titulo.trim().length > 150 -> put("titulo", "Máximo 150 caracteres")
        }
        if (datos.categoria.isBlank()) put("categoria", "Elige una categoría")
        when {
            datos.descripcion.isBlank() -> put("descripcion", "Ingresa la descripción")
            datos.descripcion.trim().length > 255 -> put("descripcion", "Máximo 255 caracteres")
        }
        if (datos.videoIds.isEmpty()) put("videoIds", "Elige al menos un video")
    }
}
