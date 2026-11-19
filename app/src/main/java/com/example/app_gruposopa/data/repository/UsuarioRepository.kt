package com.example.app_gruposopa.data.repository

import com.example.app_gruposopa.data.remote.ApiService
import com.example.app_gruposopa.data.remote.RetrofitInstance
import com.example.app_gruposopa.data.remote.dto.LoginDTO
import com.example.app_gruposopa.data.remote.dto.OpcionesNegocioDTO
import com.example.app_gruposopa.data.remote.dto.PerfilDTO
import com.example.app_gruposopa.data.remote.dto.RegistroDTO
import com.example.app_gruposopa.data.remote.dto.UsuarioDTO

// Cuentas de usuario en el servidor. Si algo falla lanza la excepción de Retrofit,
// y el ViewModel la convierte en mensaje con aErrorApi()
class UsuarioRepository(
    private val api: ApiService = RetrofitInstance.api
) {

    suspend fun ingresar(correo: String, clave: String): UsuarioDTO =
        api.ingresar(LoginDTO(correo = correo.trim(), clave = clave))

    suspend fun registrar(nombre: String, correo: String, clave: String): UsuarioDTO =
        api.registrar(RegistroDTO(nombre = nombre.trim(), correo = correo.trim(), clave = clave))

    // El perfil siempre se pide al servidor, no se lee de una copia en el celular
    suspend fun obtener(id: Long): UsuarioDTO = api.obtenerUsuario(id)

    // Tipos de negocio, tamaños e intereses que se pueden elegir (tabla opcion_negocio)
    suspend fun obtenerOpcionesNegocio(): OpcionesNegocioDTO = api.obtenerOpcionesNegocio()

    // Nombre y datos del negocio (vistas 3 y 8). El servidor reemplaza todo, por eso van todos los datos
    suspend fun actualizarPerfil(
        id: Long,
        nombre: String,
        tipoNegocio: String?,
        tamanoNegocio: String?,
        detalleNegocio: String?,
        intereses: List<String>
    ): UsuarioDTO = api.editarPerfil(
        id,
        PerfilDTO(
            nombre = nombre.trim(),
            tipoNegocio = tipoNegocio,
            tamanoNegocio = tamanoNegocio,
            detalleNegocio = detalleNegocio?.trim(),
            intereses = intereses
        )
    )
}
