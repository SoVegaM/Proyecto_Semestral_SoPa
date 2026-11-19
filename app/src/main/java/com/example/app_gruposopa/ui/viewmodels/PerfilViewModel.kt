package com.example.app_gruposopa.ui.viewmodels

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.local.PreferencesManager
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.data.repository.UsuarioRepository
import com.example.app_gruposopa.domain.model.Configuracion
import com.example.app_gruposopa.domain.model.EstadoCarga
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Vista 8 - Los datos del perfil se piden al servidor cada vez que se abre.
// La foto de perfil queda en el celular (pendiente de consultar)
class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = PreferencesManager(application)
    private val repository = UsuarioRepository()

    private val _estado = MutableStateFlow<EstadoCarga>(EstadoCarga.Cargando)
    val estado: StateFlow<EstadoCarga> = _estado.asStateFlow()

    // Cuenta tal como la tiene el servidor (null mientras no llega)
    private val _usuario = MutableStateFlow<UsuarioDTO?>(null)

    val nombre: StateFlow<String> = _usuario
        .map { it?.nombre.orEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val detalleNegocio: StateFlow<String> = _usuario
        .map { it?.detalleNegocio ?: if (it == null) "" else Configuracion.detalleNegocioVacio }
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val fotoPerfil: StateFlow<String?> = preferencesManager.fotoPerfil
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _editando = MutableStateFlow(false)
    val editando: StateFlow<Boolean> = _editando.asStateFlow()

    private val _nombreEditado = MutableStateFlow("")
    val nombreEditado: StateFlow<String> = _nombreEditado.asStateFlow()
    private val _errorNombre = MutableStateFlow<String?>(null)
    val errorNombre: StateFlow<String?> = _errorNombre.asStateFlow()

    private val _detalleEditado = MutableStateFlow("")
    val detalleEditado: StateFlow<String> = _detalleEditado.asStateFlow()
    private val _errorDetalle = MutableStateFlow<String?>(null)
    val errorDetalle: StateFlow<String?> = _errorDetalle.asStateFlow()

    // Mientras se guarda en el servidor, y su mensaje si falla (null = no se ve)
    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()
    private val _errorServidor = MutableStateFlow<String?>(null)
    val errorServidor: StateFlow<String?> = _errorServidor.asStateFlow()

    // Aviso de abajo si no se pudo cambiar la foto (null = no se ve)
    private val _errorFoto = MutableStateFlow<String?>(null)
    val errorFoto: StateFlow<String?> = _errorFoto.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoCarga.Cargando
            val usuarioId = preferencesManager.usuarioId.first()
            if (usuarioId == null) {
                _estado.value = EstadoCarga.Error("Ingresa con tu cuenta para ver tu perfil")
                return@launch
            }
            try {
                _usuario.value = repository.obtener(usuarioId)
                _estado.value = EstadoCarga.Listo
            } catch (e: Exception) {
                _estado.value = EstadoCarga.Error(e.aErrorApi().mensaje)
            }
        }
    }

    fun abrirEdicion() {
        _nombreEditado.value = nombre.value
        _detalleEditado.value = detalleNegocio.value
        _errorNombre.value = null
        _errorDetalle.value = null
        _errorServidor.value = null
        _editando.value = true
    }

    fun cerrarEdicion() {
        _editando.value = false
    }

    fun onNombreChange(nuevo: String) {
        _nombreEditado.value = nuevo
        _errorNombre.value = validarNombre(nuevo)
    }

    fun onDetalleChange(nuevo: String) {
        _detalleEditado.value = nuevo
        _errorDetalle.value = validarDetalle(nuevo)
    }

    // Primero se guarda en el servidor y, si resulta, también en el celular
    fun guardarEdicion() {
        _errorNombre.value = validarNombre(_nombreEditado.value)
        _errorDetalle.value = validarDetalle(_detalleEditado.value)
        if (_errorNombre.value != null || _errorDetalle.value != null || _guardando.value) return
        val cuenta = _usuario.value
        if (cuenta == null) {
            _errorServidor.value = "Todavía no se cargan tus datos, intenta de nuevo"
            return
        }
        viewModelScope.launch {
            _guardando.value = true
            _errorServidor.value = null
            try {
                // El servidor reemplaza todo el perfil, así que van también los datos del negocio
                _usuario.value = repository.actualizarPerfil(
                    id = cuenta.id,
                    nombre = _nombreEditado.value,
                    tipoNegocio = cuenta.tipoNegocio,
                    tamanoNegocio = cuenta.tamanoNegocio,
                    detalleNegocio = _detalleEditado.value,
                    intereses = cuenta.intereses
                )
                // El nombre de la sesión es el que saluda en el menú lateral
                preferencesManager.guardarNombreUsuario(_nombreEditado.value.trim())
                _editando.value = false
            } catch (e: Exception) {
                _errorServidor.value = e.aErrorApi().mensaje
            } finally {
                _guardando.value = false
            }
        }
    }

    // Copia la foto a la app: el permiso para leer la original se pierde al cerrarla
    fun cambiarFoto(uri: Uri) {
        viewModelScope.launch {
            val anterior = preferencesManager.fotoPerfil.first()
            val copia = withContext(Dispatchers.IO) { copiarFoto(uri) }
            if (copia == null) {
                _errorFoto.value = "No se pudo cambiar la foto"
                return@launch
            }
            preferencesManager.guardarFotoPerfil(copia.path)
            if (anterior != null) {
                withContext(Dispatchers.IO) { File(anterior).delete() }
            }
        }
    }

    fun errorFotoMostrado() {
        _errorFoto.value = null
    }

    private fun copiarFoto(uri: Uri): File? {
        val app = getApplication<Application>()
        // Nombre nuevo cada vez, si no Coil seguiría mostrando la foto anterior
        val destino = File(app.filesDir, "foto_perfil_${System.currentTimeMillis()}.jpg")
        return try {
            val entrada = app.contentResolver.openInputStream(uri) ?: return null
            entrada.use { lectura ->
                destino.outputStream().use { escritura -> lectura.copyTo(escritura) }
            }
            destino
        } catch (e: Exception) {
            destino.delete()
            null
        }
    }

    private fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Ingresa tu nombre"
        nombre.trim().length < 3 -> "Mínimo 3 caracteres"
        else -> null
    }

    private fun validarDetalle(detalle: String): String? =
        if (detalle.isBlank()) "Ingresa el tipo y tamaño de tu negocio" else null
}
