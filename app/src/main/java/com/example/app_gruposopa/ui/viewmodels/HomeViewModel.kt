package com.example.app_gruposopa.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.repository.ContenidosRepository
import com.example.app_gruposopa.domain.model.Categorias
import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.domain.usecase.FiltrarContenidosUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val repository: ContenidosRepository = ContenidosRepository.instance,
    private val filtrarContenidos: FiltrarContenidosUseCase = FiltrarContenidosUseCase()
) : ViewModel() {

    // Los videos llegan del servidor. Mientras no hay ninguno se muestra la carga o el error
    val estado: StateFlow<EstadoCarga> = combine(repository.estadoCatalogo, repository.videos) { estado, videos ->
        when {
            videos.isNotEmpty() -> EstadoCarga.Listo
            estado is EstadoCarga.Error -> estado
            // Sin videos y sin error: está cargando o el servidor no tiene videos
            estado is EstadoCarga.Cargando -> EstadoCarga.Cargando
            else -> EstadoCarga.Listo
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EstadoCarga.Cargando)

    private val _categoriaSeleccionada = MutableStateFlow(Categorias.todas)
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda: StateFlow<String> = _textoBusqueda.asStateFlow()

    // Se vuelve a filtrar solo si cambian los videos, la categoría o el texto
    val contenidosFiltrados: StateFlow<List<ContenidoMasterMartini>> =
        combine(repository.videos, _categoriaSeleccionada, _textoBusqueda) { videos, categoria, texto ->
            filtrarContenidos(videos, categoria, texto)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.obtenerVideos())

    // Último video reproducido, para "Seguir viendo" en el menú
    val ultimoVisto: StateFlow<ContenidoMasterMartini?> =
        combine(repository.ultimoVisto, repository.videos) { id, videos ->
            id?.let { videoId -> videos.find { it.id == videoId } }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // "Todas" + las categorías del servidor, en su orden
    val categorias: StateFlow<List<String>> = repository.categorias
        .map { listOf(Categorias.todas) + it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(Categorias.todas))

    // Para el banner de Escuela Única: la cantidad real de cursos
    val cantidadCursos: StateFlow<Int> = repository.cursos
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.obtenerCursos().size)

    fun seleccionarCategoria(categoria: String) {
        _categoriaSeleccionada.value = categoria
    }

    fun onTextoBusquedaChange(nuevoTexto: String) {
        _textoBusqueda.value = nuevoTexto
    }

    fun reintentar() = repository.cargarCatalogo()
}
