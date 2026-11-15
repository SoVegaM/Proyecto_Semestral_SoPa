package com.example.app_gruposopa.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.app_gruposopa.data.local.PreferencesManager
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO
import com.example.app_gruposopa.domain.model.Configuracion
import com.example.app_gruposopa.navigation.AppScreen
import com.example.app_gruposopa.navigation.NavigationEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Las pantallas le piden a este ViewModel que navegue y MainActivity hace la navegación
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = PreferencesManager(application)

    // Ajustes de Accesibilidad, MainActivity los aplica a toda la app
    val tamanoTexto: StateFlow<Float> = preferencesManager.tamanoTexto.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Configuracion.tamanoTextoBase
    )

    val altoContraste: StateFlow<Boolean> = preferencesManager.altoContraste.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val textoNegrita: StateFlow<Boolean> = preferencesManager.textoNegrita.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    // Nombre de usuario persistido en DataStore
    val nombreUsuario: StateFlow<String> = preferencesManager.nombreUsuario.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Configuracion.nombreInvitado
    )

    // true si quien ingresó es ADMIN, para mostrar la pantalla de Administración
    val esAdmin: StateFlow<Boolean> = preferencesManager.esAdmin.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    // Guarda la cuenta que respondió el servidor. Si ya tiene perfil de negocio va
    // directo a Inicio, si es nueva pasa primero por Perfil de negocio
    fun iniciarSesion(usuario: UsuarioDTO) {
        viewModelScope.launch {
            preferencesManager.guardarSesion(
                id = usuario.id,
                nombre = usuario.nombre,
                correo = usuario.correo,
                rol = usuario.rol,
                tipoNegocio = usuario.tipoNegocio,
                tamanoNegocio = usuario.tamanoNegocio,
                intereses = usuario.intereses,
                detalleNegocio = usuario.detalleNegocio
            )
            if (usuario.tipoNegocio == null) {
                navigateTo(AppScreen.PerfilNegocio.route)
            } else {
                entrarAInicio()
            }
        }
    }

    private val _navigationEvents = MutableSharedFlow<NavigationEvent>()
    val navigationEvents: SharedFlow<NavigationEvent> = _navigationEvents.asSharedFlow()

    // Curso que hay que abrir al tocar "Ver curso" en Detalle
    private val _cursoPorAbrir = MutableStateFlow<String?>(null)
    val cursoPorAbrir: StateFlow<String?> = _cursoPorAbrir.asStateFlow()

    fun navigateTo(
        route: String,
        popUpToRoute: String? = null,
        inclusive: Boolean = false,
        singleTop: Boolean = false,
        saveState: Boolean = false
    ) {
        viewModelScope.launch {
            _navigationEvents.emit(
                NavigationEvent.NavigateTo(route, popUpToRoute, inclusive, singleTop, saveState)
            )
        }
    }

    // Volver atrás
    fun navigateBack() {
        viewModelScope.launch { _navigationEvents.emit(NavigationEvent.PopBackStack) }
    }

    // Subir un nivel
    fun navigateUp() {
        viewModelScope.launch { _navigationEvents.emit(NavigationEvent.NavigateUp) }
    }

    // Para las pestañas, así no se van acumulando pantallas al cambiar
    fun irAPestana(ruta: String) {
        navigateTo(ruta, popUpToRoute = AppScreen.Inicio.route, singleTop = true, saveState = true)
    }

    // Entra a Inicio y saca Bienvenida e Ingreso del historial
    fun entrarAInicio() {
        navigateTo(AppScreen.Inicio.route, popUpToRoute = AppScreen.Bienvenida.route, inclusive = true, singleTop = true)
    }

    // Borra la sesión guardada, vuelve a Bienvenida y saca Inicio del historial
    fun cerrarSesion() {
        viewModelScope.launch {
            preferencesManager.cerrarSesion()
            navigateTo(AppScreen.Bienvenida.route, popUpToRoute = AppScreen.Inicio.route, inclusive = true, singleTop = true)
        }
    }

    fun verCurso(cursoId: String) {
        _cursoPorAbrir.value = cursoId
        irAPestana(AppScreen.Cursos.route)
    }

    fun cursoAbierto() {
        _cursoPorAbrir.value = null
    }

    fun irADetalle(videoId: String) {
        navigateTo(AppScreen.Detalle.crearRuta(videoId))
    }
}