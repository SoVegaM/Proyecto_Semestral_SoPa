package com.example.app_gruposopa.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.app_gruposopa.domain.model.Configuracion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = Configuracion.nombreDataStore)

// Claves de DataStore
data class ClavesPreferencias(
    val tamanoTexto: Preferences.Key<Float> = floatPreferencesKey("tamano_texto"),
    val altoContraste: Preferences.Key<Boolean> = booleanPreferencesKey("alto_contraste"),
    val textoNegrita: Preferences.Key<Boolean> = booleanPreferencesKey("texto_negrita"),
    val nombreUsuario: Preferences.Key<String> = stringPreferencesKey("nombre_usuario"),
    val detalleNegocio: Preferences.Key<String> = stringPreferencesKey("detalle_negocio"),
    val tipoNegocio: Preferences.Key<String> = stringPreferencesKey("tipo_negocio"),
    val tamanoNegocio: Preferences.Key<String> = stringPreferencesKey("tamano_negocio"),
    val intereses: Preferences.Key<Set<String>> = stringSetPreferencesKey("intereses"),
    val fotoPerfil: Preferences.Key<String> = stringPreferencesKey("foto_perfil"),
    val eventosInscritos: Preferences.Key<Set<String>> = stringSetPreferencesKey("eventos_inscritos"),
    // Sesión: quién ingresó, según el servidor
    val usuarioId: Preferences.Key<Long> = longPreferencesKey("usuario_id"),
    val correoUsuario: Preferences.Key<String> = stringPreferencesKey("correo_usuario"),
    val rolUsuario: Preferences.Key<String> = stringPreferencesKey("rol_usuario")
)

// Ajustes y datos del perfil guardados en el celular con DataStore
class PreferencesManager(private val context: Context) {

    private val claves = ClavesPreferencias()

    val tamanoTexto: Flow<Float> = context.dataStore.data.map { pref -> pref[claves.tamanoTexto] ?: Configuracion.tamanoTextoBase }
    val altoContraste: Flow<Boolean> = context.dataStore.data.map { pref -> pref[claves.altoContraste] ?: false }
    val textoNegrita: Flow<Boolean> = context.dataStore.data.map { pref -> pref[claves.textoNegrita] ?: false }
    val nombreUsuario: Flow<String> = context.dataStore.data.map { pref -> pref[claves.nombreUsuario] ?: Configuracion.nombreInvitado }
    val detalleNegocio: Flow<String> = context.dataStore.data.map { pref -> pref[claves.detalleNegocio] ?: Configuracion.detalleNegocioVacio }
    val tipoNegocio: Flow<String?> = context.dataStore.data.map { pref -> pref[claves.tipoNegocio] }
    val tamanoNegocio: Flow<String?> = context.dataStore.data.map { pref -> pref[claves.tamanoNegocio] }
    val intereses: Flow<Set<String>?> = context.dataStore.data.map { pref -> pref[claves.intereses] }
    val fotoPerfil: Flow<String?> = context.dataStore.data.map { pref -> pref[claves.fotoPerfil] }
    val eventosInscritos: Flow<Set<String>> = context.dataStore.data.map { pref -> pref[claves.eventosInscritos] ?: emptySet() }
    // null si nadie ha ingresado
    val usuarioId: Flow<Long?> = context.dataStore.data.map { pref -> pref[claves.usuarioId] }
    val esAdmin: Flow<Boolean> = context.dataStore.data.map { pref -> pref[claves.rolUsuario] == "ADMIN" }

    // Al ingresar o registrarse se guarda lo que mandó el servidor
    suspend fun guardarSesion(
        id: Long,
        nombre: String,
        correo: String,
        rol: String,
        tipoNegocio: String?,
        tamanoNegocio: String?,
        intereses: List<String>,
        detalleNegocio: String?
    ) {
        context.dataStore.edit { pref ->
            pref[claves.usuarioId] = id
            pref[claves.nombreUsuario] = nombre
            pref[claves.correoUsuario] = correo
            pref[claves.rolUsuario] = rol
            // Si la cuenta todavía no tiene perfil de negocio, no quedan datos de otra cuenta
            if (tipoNegocio != null) pref[claves.tipoNegocio] = tipoNegocio else pref.remove(claves.tipoNegocio)
            if (tamanoNegocio != null) pref[claves.tamanoNegocio] = tamanoNegocio else pref.remove(claves.tamanoNegocio)
            if (intereses.isNotEmpty()) pref[claves.intereses] = intereses.toSet() else pref.remove(claves.intereses)
            val detalle = detalleNegocio
                ?: if (tipoNegocio != null && tamanoNegocio != null) "$tipoNegocio - $tamanoNegocio" else null
            if (detalle != null) pref[claves.detalleNegocio] = detalle else pref.remove(claves.detalleNegocio)
        }
    }

    // Borra la sesión y los datos de la cuenta. Los ajustes de Accesibilidad se mantienen
    suspend fun cerrarSesion() {
        context.dataStore.edit { pref ->
            listOf(
                claves.usuarioId, claves.correoUsuario, claves.rolUsuario, claves.nombreUsuario,
                claves.detalleNegocio, claves.tipoNegocio, claves.tamanoNegocio, claves.intereses,
                claves.fotoPerfil, claves.eventosInscritos
            ).forEach { pref.remove(it) }
        }
    }

    suspend fun guardarAjustes(tamano: Float, contraste: Boolean, negrita: Boolean) {
        context.dataStore.edit { pref ->
            pref[claves.tamanoTexto] = tamano
            pref[claves.altoContraste] = contraste
            pref[claves.textoNegrita] = negrita
        }
    }

    suspend fun guardarNombreUsuario(nombre: String) {
        context.dataStore.edit { pref ->
            pref[claves.nombreUsuario] = nombre
        }
    }

    suspend fun guardarPerfil(nombre: String, detalle: String) {
        context.dataStore.edit { pref ->
            pref[claves.nombreUsuario] = nombre
            pref[claves.detalleNegocio] = detalle
        }
    }

    suspend fun guardarNegocio(tipo: String, tamano: String, interesesElegidos: Set<String>) {
        context.dataStore.edit { pref ->
            pref[claves.tipoNegocio] = tipo
            pref[claves.tamanoNegocio] = tamano
            pref[claves.intereses] = interesesElegidos
            pref[claves.detalleNegocio] = "$tipo - $tamano"
        }
    }

    suspend fun guardarFotoPerfil(ruta: String) {
        context.dataStore.edit { pref ->
            pref[claves.fotoPerfil] = ruta
        }
    }

    suspend fun alternarEvento(id: String) {
        context.dataStore.edit { pref ->
            val actuales = pref[claves.eventosInscritos] ?: emptySet()
            pref[claves.eventosInscritos] = if (id in actuales) actuales - id else actuales + id
        }
    }
}