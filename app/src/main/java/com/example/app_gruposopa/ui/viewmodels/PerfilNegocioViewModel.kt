package com.example.app_gruposopa.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.local.PreferencesManager
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.data.repository.UsuarioRepository
import com.example.app_gruposopa.domain.model.EstadoCarga
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Vista 3 - Las opciones y lo que la cuenta ya eligió vienen del servidor. Exige al menos un interés
class PerfilNegocioViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = PreferencesManager(application)
    private val repository = UsuarioRepository()

    private val _estado = MutableStateFlow<EstadoCarga>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga> = _estado.asStateFlow()

    // Opciones de cada pregunta (tabla opcion_negocio)
    private val _tipos = MutableStateFlow<List<String>>(emptyList())
    val tipos: StateFlow<List<String>> = _tipos.asStateFlow()
    private val _tamanos = MutableStateFlow<List<String>>(emptyList())
    val tamanos: StateFlow<List<String>> = _tamanos.asStateFlow()
    private val _opcionesIntereses = MutableStateFlow<List<String>>(emptyList())
    val opcionesIntereses: StateFlow<List<String>> = _opcionesIntereses.asStateFlow()

    // Lo elegido
    private val _tipo = MutableStateFlow("")
    val tipo: StateFlow<String> = _tipo.asStateFlow()

    private val _tamano = MutableStateFlow("")
    val tamano: StateFlow<String> = _tamano.asStateFlow()

    private val _intereses = MutableStateFlow<Set<String>>(emptySet())
    val intereses: StateFlow<Set<String>> = _intereses.asStateFlow()

    private val _errorIntereses = MutableStateFlow<String?>(null)
    val errorIntereses: StateFlow<String?> = _errorIntereses.asStateFlow()

    // Mientras se guarda en el servidor
    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    // Mensaje si el servidor no pudo guardar (null = no se ve)
    private val _errorServidor = MutableStateFlow<String?>(null)
    val errorServidor: StateFlow<String?> = _errorServidor.asStateFlow()

    // Cuenta tal como la tiene el servidor (se necesita su nombre para guardar)
    private var usuario: UsuarioDTO? = null

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            val usuarioId = preferencesManager.usuarioId.first()
            if (usuarioId == null) {
                _estado.value = EstadoCarga.Error(SIN_SESION)
                return@launch
            }
            try {
                // coroutineScope: si un pedido falla, el error llega al catch y no cierra la app
                val (listas, datos) = coroutineScope {
                    val opciones = async { repository.obtenerOpcionesNegocio() }
                    val cuenta = async { repository.obtener(usuarioId) }
                    opciones.await() to cuenta.await()
                }
                usuario = datos
                _tipos.value = listas.tipos
                _tamanos.value = listas.tamanos
                _opcionesIntereses.value = listas.intereses
                // Si la cuenta ya eligió, parte con eso. Si es nueva, con opciones sugeridas
                _tipo.value = datos.tipoNegocio ?: listas.tipos.firstOrNull().orEmpty()
                _tamano.value = datos.tamanoNegocio ?: listas.tamanos.getOrNull(1) ?: listas.tamanos.firstOrNull().orEmpty()
                _intereses.value = datos.intereses.toSet().ifEmpty { listas.intereses.take(2).toSet() }
                _estado.value = EstadoCarga.Listo
            } catch (e: Exception) {
                _estado.value = EstadoCarga.Error(e.aErrorApi().mensaje)
            }
        }
    }

    fun seleccionarTipo(nuevo: String) {
        _tipo.value = nuevo
    }

    fun seleccionarTamano(nuevo: String) {
        _tamano.value = nuevo
    }

    fun alternarInteres(interes: String) {
        val actuales = _intereses.value
        _intereses.value = if (interes in actuales) actuales - interes else actuales + interes
        _errorIntereses.value = validarIntereses()
    }

    fun guardar(alTerminar: () -> Unit) {
        _errorIntereses.value = validarIntereses()
        val cuenta = usuario
        if (_errorIntereses.value != null || _guardando.value || cuenta == null) return
        viewModelScope.launch {
            _guardando.value = true
            _errorServidor.value = null
            try {
                repository.actualizarPerfil(
                    id = cuenta.id,
                    nombre = cuenta.nombre,
                    tipoNegocio = _tipo.value,
                    tamanoNegocio = _tamano.value,
                    detalleNegocio = "${_tipo.value} - ${_tamano.value}",
                    intereses = _intereses.value.toList()
                )
                alTerminar()
            } catch (e: Exception) {
                _errorServidor.value = e.aErrorApi().mensaje
            } finally {
                _guardando.value = false
            }
        }
    }

    private fun validarIntereses(): String? =
        if (_intereses.value.isEmpty()) "Elige al menos un interés" else null

    companion object {
        private const val SIN_SESION = "Ingresa con tu cuenta para completar tu negocio"
    }
}
