package com.example.app_gruposopa.data.remote.dto

// El servidor nunca devuelve la clave. El rol es "CLIENTE" o "ADMIN"
data class UsuarioDTO(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String,
    val tipoNegocio: String?,
    val tamanoNegocio: String?,
    val detalleNegocio: String?,
    val intereses: List<String>
) {
    val esAdmin: Boolean get() = rol == "ADMIN"
}

data class RegistroDTO(
    val nombre: String,
    val correo: String,
    val clave: String
)

data class LoginDTO(
    val correo: String,
    val clave: String
)

// Editar perfil (vista 8) y perfil de negocio (vista 3)
data class PerfilDTO(
    val nombre: String,
    val tipoNegocio: String?,
    val tamanoNegocio: String?,
    val detalleNegocio: String?,
    val intereses: List<String>
)

data class RolDTO(
    val rol: String
)

// Así responde el servidor cuando algo falla: {"error": "...", "campos": {...}}
data class ErrorDTO(
    val error: String?,
    val campos: Map<String, String>?
)
