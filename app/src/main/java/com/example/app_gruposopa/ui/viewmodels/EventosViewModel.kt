package com.example.app_gruposopa.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.local.PreferencesManager
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.repository.EventosRepository
import com.example.app_gruposopa.domain.model.EstadoCarga
import com.example.app_gruposopa.domain.model.Evento
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Vista 7 - Los eventos y las inscripciones se guardan en el servidor
class EventosViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = PreferencesManager(application)
    private val repository = EventosRepository()

    private val _estado = MutableStateFlow<EstadoCarga>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga> = _estado.asStateFlow()

    private val _eventos = MutableStateFlow<List<Evento>>(emptyList())
    val eventos: StateFlow<List<Evento>> = _eventos.asStateFlow()

    // Evento -> id de la inscripción, que se necesita para cancelar
    private val _inscripciones = MutableStateFlow<Map<String, Long>>(emptyMap())
    val inscritos: StateFlow<Set<String>> = _inscripciones
        .map { it.keys }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Evento que se está inscribiendo o cancelando, su botón espera la respuesta
    private val _procesando = MutableStateFlow<String?>(null)
    val procesando: StateFlow<String?> = _procesando.asStateFlow()

    // Aviso para el Toast (null = no hay nada que mostrar)
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    // La pantalla lo llama cada vez que se abre, así aparecen los eventos que agregó el admin.
    // La ruedita sale solo la primera vez, después se cambia la lista sin parpadear
    fun cargar() {
        viewModelScope.launch {
            if (_eventos.value.isEmpty()) _estado.value = EstadoCarga.Cargando
            val usuarioId = preferencesManager.usuarioId.first()
            if (usuarioId == null) {
                _estado.value = EstadoCarga.Error(SIN_SESION)
                return@launch
            }
            try {
                // coroutineScope: si un pedido falla, el error llega al catch y no cierra la app
                coroutineScope {
                    val eventos = async { repository.obtenerEventos() }
                    val inscripciones = async { repository.obtenerInscripciones(usuarioId) }
                    _eventos.value = eventos.await()
                    _inscripciones.value = inscripciones.await().associate { it.eventoId to it.id }
                }
                _estado.value = EstadoCarga.Listo
            } catch (e: Exception) {
                _estado.value = EstadoCarga.Error(e.aErrorApi().mensaje)
            }
        }
    }

    // Si ya está inscrito cancela, si no lo inscribe
    fun alternarInscripcion(evento: Evento) {
        if (_procesando.value != null) return
        viewModelScope.launch {
            _procesando.value = evento.id
            try {
                val inscripcionId = _inscripciones.value[evento.id]
                if (inscripcionId != null) {
                    repository.cancelar(inscripcionId)
                    _inscripciones.value = _inscripciones.value - evento.id
                    _mensaje.value = "Inscripción cancelada"
                } else {
                    val usuarioId = preferencesManager.usuarioId.first()
                    if (usuarioId == null) {
                        _mensaje.value = SIN_SESION
                        return@launch
                    }
                    val nueva = repository.inscribir(usuarioId, evento.id)
                    _inscripciones.value = _inscripciones.value + (evento.id to nueva.id)
                    _mensaje.value = "Inscrito con éxito a ${evento.titulo}"
                }
                // Se vuelven a pedir los eventos para que los cupos queden al día
                _eventos.value = repository.obtenerEventos()
            } catch (e: Exception) {
                // Ej: "No quedan cupos para este evento"
                _mensaje.value = e.aErrorApi().mensaje
            } finally {
                _procesando.value = null
            }
        }
    }

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    companion object {
        private const val SIN_SESION = "Ingresa con tu cuenta para inscribirte a los eventos"
    }
}
