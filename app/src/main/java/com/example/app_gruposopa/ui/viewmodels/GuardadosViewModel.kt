package com.example.app_gruposopa.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.repository.ContenidosRepository
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.domain.model.Configuracion
import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.TipoContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Filtros de Mis guardados. Todos va con tipo null
enum class FiltroGuardados(val etiqueta: String, val tipo: TipoContenido?) {
    TODOS("Todos", null),
    RECETAS("Recetas", TipoContenido.RECETA),
    TECNICAS("Técnicas", TipoContenido.TECNICA)
}

class GuardadosViewModel(
    private val repository: ContenidosRepository = ContenidosRepository.instance
) : ViewModel() {

    private val _filtro = MutableStateFlow(FiltroGuardados.TODOS)
    val filtro: StateFlow<FiltroGuardados> = _filtro.asStateFlow()

    // Lista completa sin filtro (la más nueva primero), para el mensaje cuando no hay nada.
    // Los ids y los datos del video vienen del servidor. Si el admin borró un video, no aparece
    val guardados: StateFlow<List<ContenidoMasterMartini>> =
        combine(repository.guardadosRecientes, repository.videos) { ids, videos ->
            val catalogo = videos.associateBy { it.id }
            ids.mapNotNull { catalogo[it] }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Nota de cada guardado (videoId -> texto)
    val notas: StateFlow<Map<String, String>> = repository.notas

    val guardadosFiltrados: StateFlow<List<ContenidoMasterMartini>> =
        combine(guardados, _filtro) { lista, filtro ->
            if (filtro.tipo == null) lista else lista.filter { it.tipo == filtro.tipo }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Si el servidor no responde se muestra el error en vez de la lista
    val estado: StateFlow<EstadoCarga> = repository.estadoCatalogo

    fun reintentar() = repository.cargarCatalogo()

    fun seleccionarFiltro(filtro: FiltroGuardados) {
        _filtro.value = filtro
    }

    // Aviso si el servidor no pudo guardar el cambio (null = no hay nada que mostrar)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun guardarNota(videoId: String, nota: String) {
        viewModelScope.launch {
            try {
                repository.actualizarNota(videoId, nota.take(Configuracion.largoMaximoNota))
            } catch (e: Exception) {
                _mensaje.value = e.aErrorApi().mensaje
            }
        }
    }

    fun quitarGuardado(videoId: String) {
        if (!repository.esGuardado(videoId)) return
        viewModelScope.launch {
            try {
                repository.quitarGuardado(videoId)
            } catch (e: Exception) {
                _mensaje.value = e.aErrorApi().mensaje
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }
}