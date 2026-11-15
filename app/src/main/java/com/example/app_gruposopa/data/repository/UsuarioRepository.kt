package com.example.app_gruposopa.data.repository

import com.example.app_gruposopa.data.remote.ApiService
import com.example.app_gruposopa.data.remote.RetrofitInstance
import com.example.app_gruposopa.data.remote.dto.LoginDTO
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
}
