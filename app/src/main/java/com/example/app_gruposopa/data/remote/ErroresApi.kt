package com.example.app_gruposopa.data.remote

import com.example.app_gruposopa.data.remote.dto.ErrorDTO
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

// Error de la API listo para mostrar: el mensaje general y, si falló una validación,
// el error de cada campo (ej: "correo" -> "Correo no válido")
data class ErrorApi(
    val mensaje: String,
    val campos: Map<String, String> = emptyMap()
)

// La respuesta de error solo se puede leer una vez, por eso se lee todo de una
fun Throwable.aErrorApi(): ErrorApi = when (this) {
    // El servidor respondió con un error: se usa su mensaje (ej: "Ya existe una cuenta con ese correo")
    is HttpException -> {
        val cuerpo = leerError(this)
        val campos = cuerpo?.campos.orEmpty()
        ErrorApi(
            // Si falló una validación se dice cuál, no solo "Datos no válidos"
            mensaje = campos.values.joinToString(". ").ifEmpty { null }
                ?: cuerpo?.error
                ?: "El servidor respondió con un error (${code()})",
            campos = campos
        )
    }
    // No hubo respuesta: servidor apagado, sin internet o dirección equivocada
    is IOException -> ErrorApi("No se pudo conectar con el servidor. Revisa tu conexión e intenta de nuevo.")
    // Avisos de la propia app, ej: "Ingresa con tu cuenta..."
    is IllegalStateException -> ErrorApi(message ?: "Ocurrió un error inesperado")
    else -> ErrorApi("Ocurrió un error inesperado")
}

private fun leerError(e: HttpException): ErrorDTO? = try {
    e.response()?.errorBody()?.string()?.let { Gson().fromJson(it, ErrorDTO::class.java) }
} catch (_: Exception) {
    null
}
