package com.example.app_gruposopa.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.remote.aErrorApi
import com.example.app_gruposopa.data.remote.dto.EventoDTO
import com.example.app_gruposopa.data.remote.dto.EventoRequestDTO
import com.example.app_gruposopa.data.repository.AdminRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FormularioEvento(
    val id: String? = null, // null = evento nuevo
    val titulo: String = "",
    val detalle: String = "",
    // Como la manda el servidor: "2026-12-15"
    val fecha: String = "",
    val cupos: String = "",
    // Al editar: la fecha que ya tenía y cuántos inscritos hay
    val fechaOriginal: String = "",
    val inscritos: Int = 0,
    val errores: Map<String, String> = emptyMap()
)

// Administración - Agregar o editar un evento
class FormularioEventoViewModel(
    private val repository: AdminRepository = AdminRepository()
) : ViewModel() {

    private val _formulario = MutableStateFlow(FormularioEvento())
    val formulario: StateFlow<FormularioEvento> = _formulario.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _errorServidor = MutableStateFlow<String?>(null)
    val errorServidor: StateFlow<String?> = _errorServidor.asStateFlow()

    private val _guardado = MutableStateFlow<String?>(null)
    val guardado: StateFlow<String?> = _guardado.asStateFlow()

    fun abrir(evento: EventoDTO?) {
        _formulario.value = if (evento == null) FormularioEvento() else FormularioEvento(
            id = evento.id,
            titulo = evento.titulo,
            detalle = evento.detalle,
            fecha = evento.fecha,
            cupos = evento.cupos.toString(),
            fechaOriginal = evento.fecha,
            inscritos = evento.cupos - evento.cuposDisponibles
        )
        _errorServidor.value = null
        _guardado.value = null
    }

    fun onTituloChange(nuevo: String) = cambiar("titulo") { it.copy(titulo = nuevo) }
    fun onDetalleChange(nuevo: String) = cambiar("detalle") { it.copy(detalle = nuevo) }
    fun onFechaChange(nueva: String) = cambiar("fecha") { it.copy(fecha = nueva) }
    // Solo se dejan escribir números. No se corta el largo: si se pasa, se muestra el error
    fun onCuposChange(nuevo: String) = cambiar("cupos") { it.copy(cupos = nuevo.filter(Char::isDigit)) }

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
                val pedido = EventoRequestDTO(
                    titulo = datos.titulo.trim(),
                    detalle = datos.detalle.trim(),
                    fecha = datos.fecha,
                    cupos = datos.cupos.toInt()
                )
                repository.guardarEvento(datos.id, pedido)
                _guardado.value = if (datos.id == null) "Evento agregado" else "Evento actualizado"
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

    private fun cambiar(campo: String, cambio: (FormularioEvento) -> FormularioEvento) {
        val nuevo = cambio(_formulario.value)
        val error = validar(nuevo)[campo]
        val errores = if (error == null) nuevo.errores - campo else nuevo.errores + (campo to error)
        _formulario.value = nuevo.copy(errores = errores)
        _errorServidor.value = null
    }

    private fun validar(datos: FormularioEvento): Map<String, String> = buildMap {
        when {
            datos.titulo.isBlank() -> put("titulo", "Ingresa el título")
            datos.titulo.trim().length > 150 -> put("titulo", "Máximo 150 caracteres")
        }
        when {
            datos.detalle.isBlank() -> put("detalle", "Ingresa el detalle")
            datos.detalle.trim().length > 255 -> put("detalle", "Máximo 255 caracteres")
        }
        // Las fechas "aaaa-mm-dd" se pueden comparar como texto.
        // Si al editar se deja la misma fecha no se revisa, aunque ya haya pasado
        when {
            datos.fecha.isBlank() -> put("fecha", "Elige la fecha")
            datos.fecha != datos.fechaOriginal && datos.fecha < hoy() -> put("fecha", "La fecha ya pasó")
        }
        val cupos = datos.cupos.toIntOrNull()
        when {
            datos.cupos.isBlank() -> put("cupos", "Ingresa los cupos")
            // null aquí es un número tan largo que no cabe en un Int
            cupos == null || cupos > 9999 -> put("cupos", "Máximo 9999 cupos")
            cupos < 1 -> put("cupos", "Debe tener al menos 1 cupo")
            cupos < datos.inscritos -> put("cupos", "Ya hay ${datos.inscritos} inscritos, los cupos no pueden ser menos")
        }
    }

    private fun hoy(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
