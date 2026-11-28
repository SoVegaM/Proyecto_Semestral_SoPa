package cl.mastermartini.api.dto

import cl.mastermartini.api.model.Rol
import cl.mastermartini.api.model.Usuario
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

// Las mismas reglas que valida la app en la vista 2.
// En Kotlin las anotaciones van con "@field:" para que se apliquen al campo
data class RegistroRequestDTO(
    @field:NotBlank(message = "Ingresa tu nombre")
    @field:Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
    val nombre: String = "",

    // Se aceptan espacios alrededor porque el servicio los quita (igual que en el ingreso).
    // Máximo 120, como la columna de MySQL
    @field:NotBlank(message = "Ingresa tu correo")
    @field:Pattern(regexp = "^\\s*[^\\s@]+@[^\\s@]+\\.[^\\s@]+\\s*$", message = "Correo no válido")
    @field:Size(max = 120, message = "Máximo 120 caracteres")
    val correo: String = "",

    @field:NotBlank(message = "Ingresa tu contraseña")
    @field:Size(min = 6, max = 100, message = "La contraseña debe tener al menos 6 caracteres")
    val clave: String = ""
)

data class LoginRequestDTO(
    @field:NotBlank(message = "Ingresa tu correo")
    val correo: String = "",

    @field:NotBlank(message = "Ingresa tu contraseña")
    val clave: String = ""
)

// Editar perfil (vista 8) y perfil de negocio (vista 3)
data class PerfilRequestDTO(
    @field:NotBlank(message = "Ingresa tu nombre")
    @field:Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
    val nombre: String = "",

    val tipoNegocio: String? = null,
    val tamanoNegocio: String? = null,

    @field:Size(max = 200, message = "Máximo 200 caracteres")
    val detalleNegocio: String? = null,

    @field:NotEmpty(message = "Elige al menos un interés")
    val intereses: List<String> = emptyList()
)

// Cambiar el rol de un usuario (admin)
data class RolRequestDTO(
    @field:NotNull(message = "Elige un rol")
    val rol: Rol? = null
)

// La clave nunca se devuelve. Con el rol la app sabe si mostrar Administración
data class UsuarioResponseDTO(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: Rol,
    val tipoNegocio: String?,
    val tamanoNegocio: String?,
    val detalleNegocio: String?,
    val intereses: List<String>
)

fun Usuario.aDTO() = UsuarioResponseDTO(
    id = id ?: 0,
    nombre = nombre,
    correo = correo,
    rol = rol,
    tipoNegocio = tipoNegocio,
    tamanoNegocio = tamanoNegocio,
    detalleNegocio = detalleNegocio,
    intereses = intereses.sorted()
)
