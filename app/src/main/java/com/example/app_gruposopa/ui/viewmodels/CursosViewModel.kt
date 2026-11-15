package com.example.app_gruposopa.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.app_gruposopa.data.repository.ContenidosRepository
import com.example.app_gruposopa.domain.model.ContenidoMasterMartini
import com.example.app_gruposopa.domain.model.Curso
import com.example.app_gruposopa.domain.model.EstadoCarga
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CursosViewModel(
    private val repository: ContenidosRepository = ContenidosRepository.instance
) : ViewModel() {

    // Vienen del servidor (los carga ContenidosRepository al abrir la app)
    val cursos: StateFlow<List<Curso>> = repository.cursos
    val estado: StateFlow<EstadoCarga> = repository.estadoCatalogo
    val videosVistos: StateFlow<Set<String>> = repository.videosVistos

    private val _cursosExpandidos = MutableStateFlow<Set<String>>(emptySet())
    val cursosExpandidos: StateFlow<Set<String>> = _cursosExpandidos.asStateFlow()

    fun toggleExpandido(cursoId: String) {
        _cursosExpandidos.update { actual ->
            if (actual.contains(cursoId)) actual - cursoId else actual + cursoId
        }
    }

    fun expandir(cursoId: String) {
        _cursosExpandidos.update { it + cursoId }
    }

    fun obtenerModulos(curso: Curso): List<ContenidoMasterMartini> {
        return repository.obtenerVideosPorIds(curso.videoIds)
    }

    fun reintentar() = repository.cargarCatalogo()

}
