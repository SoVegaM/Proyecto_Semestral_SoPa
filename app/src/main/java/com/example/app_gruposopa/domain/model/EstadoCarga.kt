package com.example.app_gruposopa.domain.model

// En qué va un pedido al servidor. Las pantallas muestran la ruedita, el contenido o el error
sealed interface EstadoCarga {
    data object Cargando : EstadoCarga
    data object Listo : EstadoCarga
    data class Error(val mensaje: String) : EstadoCarga
}
