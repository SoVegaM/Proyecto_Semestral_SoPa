package cl.mastermartini.api.exception

// Cada una se convierte en un código HTTP en ManejadorErrores

// 404: lo que se busca no existe
class NoEncontradoException(mensaje: String) : RuntimeException(mensaje)

// 409: choca con algo que ya existe (correo repetido, ya inscrito, sin cupos)
class ConflictoException(mensaje: String) : RuntimeException(mensaje)

// 401: correo o contraseña incorrectos
class NoAutorizadoException(mensaje: String) : RuntimeException(mensaje)

// 403: la cuenta existe pero no tiene permiso (ej: un CLIENTE que intenta borrar un video)
class SinPermisoException(mensaje: String) : RuntimeException(mensaje)

// 400: los datos pasan las validaciones del DTO pero no calzan (ej: un curso con un video que no existe)
class DatoInvalidoException(mensaje: String) : RuntimeException(mensaje)
