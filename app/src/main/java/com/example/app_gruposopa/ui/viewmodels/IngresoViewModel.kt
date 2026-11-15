package com.example.app_gruposopa.ui.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Vista 2 - Valida cada campo al escribir y todos de nuevo al enviar.
// Si están bien, el servidor revisa la cuenta (ingreso) o la crea (registro)
class IngresoViewModel(
    private val repository: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    // Mientras espera al servidor: el botón muestra la ruedita y no se puede tocar de nuevo
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // Mensaje del servidor, ej: "Correo o contraseña incorrectos" (null = no se ve)
    private val _errorServidor = MutableStateFlow<String?>(null)
    val errorServidor: StateFlow<String?> = _errorServidor.asStateFlow()

    // Cuenta que respondió el servidor. La pantalla la recibe, navega y llama a ingresoAtendido()
    private val _usuarioIngresado = MutableStateFlow<UsuarioDTO?>(null)
    val usuarioIngresado: StateFlow<UsuarioDTO?> = _usuarioIngresado.asStateFlow()

    private val _esRegistro = MutableStateFlow(false)
    val esRegistro: StateFlow<Boolean> = _esRegistro.asStateFlow()

    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre.asStateFlow()
    private val _errorNombre = MutableStateFlow<String?>(null)
    val errorNombre: StateFlow<String?> = _errorNombre.asStateFlow()

    private val _correo = MutableStateFlow("")
    val correo: StateFlow<String> = _correo.asStateFlow()
    private val _errorCorreo = MutableStateFlow<String?>(null)
    val errorCorreo: StateFlow<String?> = _errorCorreo.asStateFlow()

    private val _clave = MutableStateFlow("")
    val clave: StateFlow<String> = _clave.asStateFlow()
    private val _errorClave = MutableStateFlow<String?>(null)
    val errorClave: StateFlow<String?> = _errorClave.asStateFlow()

    fun cambiarModo(registro: Boolean) {
        _esRegistro.value = registro
        _errorServidor.value = null
        // Lo que ya está escrito se sigue validando, lo vacío no marca error todavía
        _errorNombre.value = if (_nombre.value.isEmpty()) null else validarNombre(_nombre.value)
        _errorCorreo.value = if (_correo.value.isEmpty()) null else validarCorreo(_correo.value)
        _errorClave.value = if (_clave.value.isEmpty()) null else validarClave(_clave.value)
    }

    // Al escribir se borra el aviso del servidor, ya no corresponde a lo que hay en pantalla
    fun onNombreChange(nuevo: String) {
        _nombre.value = nuevo
        _errorNombre.value = validarNombre(nuevo)
        _errorServidor.value = null
    }

    fun onCorreoChange(nuevo: String) {
        _correo.value = nuevo
        _errorCorreo.value = validarCorreo(nuevo)
        _errorServidor.value = null
    }

    fun onClaveChange(nueva: String) {
        _clave.value = nueva
        _errorClave.value = validarClave(nueva)
        _errorServidor.value = null
    }

    // Valida en el celular y, si está todo bien, le pregunta al servidor
    fun enviar() {
        if (_cargando.value) return
        _errorNombre.value = if (_esRegistro.value) validarNombre(_nombre.value) else null
        _errorCorreo.value = validarCorreo(_correo.value)
        _errorClave.value = validarClave(_clave.value)

        val hayErrores = _errorNombre.value != null || _errorCorreo.value != null || _errorClave.value != null
        if (hayErrores) return

        viewModelScope.launch {
            _cargando.value = true
            _errorServidor.value = null
            try {
                _usuarioIngresado.value = if (_esRegistro.value) {
                    repository.registrar(_nombre.value, _correo.value, _clave.value)
                } else {
                    repository.ingresar(_correo.value, _clave.value)
                }
            } catch (e: Exception) {
                val error = e.aErrorApi()
                // Si el servidor rechazó algún campo, el error va debajo de ese campo
                error.campos["nombre"]?.let { _errorNombre.value = it }
                error.campos["correo"]?.let { _errorCorreo.value = it }
                error.campos["clave"]?.let { _errorClave.value = it }
                _errorServidor.value = error.mensaje
            } finally {
                _cargando.value = false
            }
        }
    }

    fun ingresoAtendido() {
        _usuarioIngresado.value = null
    }

    private fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "Ingresa tu nombre"
        nombre.trim().length < 3 -> "Mínimo 3 caracteres"
        else -> null
    }

    private fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "Ingresa tu correo"
        !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Correo no válido"
        else -> null
    }

    private fun validarClave(clave: String): String? = when {
        clave.isBlank() -> "Ingresa tu contraseña"
        clave.length < 6 -> "Mínimo 6 caracteres"
        else -> null
    }
}
