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
    val fotoPerfil: Preferences.Key<String> = stringPreferencesKey("foto_perfil"),
    // Sesión: quién ingresó, según el servidor
    val usuarioId: Preferences.Key<Long> = longPreferencesKey("usuario_id"),
    val nombreUsuario: Preferences.Key<String> = stringPreferencesKey("nombre_usuario"),
    val correoUsuario: Preferences.Key<String> = stringPreferencesKey("correo_usuario"),
    val rolUsuario: Preferences.Key<String> = stringPreferencesKey("rol_usuario"),
    // Ya no se usan (esos datos ahora vienen del servidor). Se borran al cerrar sesión
    val detalleNegocio: Preferences.Key<String> = stringPreferencesKey("detalle_negocio"),
    val tipoNegocio: Preferences.Key<String> = stringPreferencesKey("tipo_negocio"),
    val tamanoNegocio: Preferences.Key<String> = stringPreferencesKey("tamano_negocio"),
    val intereses: Preferences.Key<Set<String>> = stringSetPreferencesKey("intereses"),
    val eventosInscritos: Preferences.Key<Set<String>> = stringSetPreferencesKey("eventos_inscritos")
)

// Lo que se guarda en el celular con DataStore: los ajustes de Accesibilidad (son de este celular),
// la foto de perfil (pendiente de consultar) y la sesión. Los datos de la cuenta vienen del servidor
class PreferencesManager(private val context: Context) {

    private val claves = ClavesPreferencias()

    val tamanoTexto: Flow<Float> = context.dataStore.data.map { pref -> pref[claves.tamanoTexto] ?: Configuracion.tamanoTextoBase }
    val altoContraste: Flow<Boolean> = context.dataStore.data.map { pref -> pref[claves.altoContraste] ?: false }
    val textoNegrita: Flow<Boolean> = context.dataStore.data.map { pref -> pref[claves.textoNegrita] ?: false }
    val fotoPerfil: Flow<String?> = context.dataStore.data.map { pref -> pref[claves.fotoPerfil] }
    // null si nadie ha ingresado
    val usuarioId: Flow<Long?> = context.dataStore.data.map { pref -> pref[claves.usuarioId] }
    // Para el saludo del menú lateral
    val nombreUsuario: Flow<String> = context.dataStore.data.map { pref -> pref[claves.nombreUsuario] ?: Configuracion.nombreInvitado }
    val esAdmin: Flow<Boolean> = context.dataStore.data.map { pref -> pref[claves.rolUsuario] == "ADMIN" }

    // Al ingresar o registrarse se guarda quién es, según lo que respondió el servidor
    suspend fun guardarSesion(id: Long, nombre: String, correo: String, rol: String) {
        context.dataStore.edit { pref ->
            pref[claves.usuarioId] = id
            pref[claves.nombreUsuario] = nombre
            pref[claves.correoUsuario] = correo
            pref[claves.rolUsuario] = rol
        }
    }

    // Borra la sesión y lo de la cuenta. Los ajustes de Accesibilidad se mantienen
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

    // Cuando se edita el nombre en Perfil, para que el menú salude con el nuevo
    suspend fun guardarNombreUsuario(nombre: String) {
        context.dataStore.edit { pref ->
            pref[claves.nombreUsuario] = nombre
        }
    }

    suspend fun guardarFotoPerfil(ruta: String) {
        context.dataStore.edit { pref ->
            pref[claves.fotoPerfil] = ruta
        }
    }
}
