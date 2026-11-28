package cl.mastermartini.api.exception

import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.resource.NoResourceFoundException
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

// Todos los errores salen como JSON: {"error": "..."}, así la app puede mostrar el mensaje
@RestControllerAdvice
class ManejadorErrores {

    private val log = LoggerFactory.getLogger(javaClass)

    // 400: falló alguna validación del DTO. Devuelve el error de cada campo
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun validacion(ex: MethodArgumentNotValidException): ResponseEntity<Map<String, Any>> {
        val campos = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Dato no válido") }
        return ResponseEntity.badRequest().body(mapOf("error" to "Datos no válidos", "campos" to campos))
    }

    // 400: el JSON viene mal escrito o con un tipo de dato equivocado
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun jsonMalo(ex: HttpMessageNotReadableException): ResponseEntity<Map<String, Any>> =
        ResponseEntity.badRequest().body(mapOf("error" to "El cuerpo de la petición no es válido"))

    @ExceptionHandler(NoEncontradoException::class)
    fun noEncontrado(ex: NoEncontradoException) = respuesta(HttpStatus.NOT_FOUND, ex.message)

    @ExceptionHandler(ConflictoException::class)
    fun conflicto(ex: ConflictoException) = respuesta(HttpStatus.CONFLICT, ex.message)

    @ExceptionHandler(NoAutorizadoException::class)
    fun noAutorizado(ex: NoAutorizadoException) = respuesta(HttpStatus.UNAUTHORIZED, ex.message)

    @ExceptionHandler(SinPermisoException::class)
    fun sinPermiso(ex: SinPermisoException) = respuesta(HttpStatus.FORBIDDEN, ex.message)

    @ExceptionHandler(DatoInvalidoException::class)
    fun datoInvalido(ex: DatoInvalidoException) = respuesta(HttpStatus.BAD_REQUEST, ex.message)

    // 404: la dirección no existe (ej: /api/v1/nada)
    @ExceptionHandler(NoResourceFoundException::class)
    fun rutaNoExiste(ex: NoResourceFoundException) =
        respuesta(HttpStatus.NOT_FOUND, "No existe la dirección /${ex.resourcePath}")

    // 405: la dirección existe pero no con ese método (ej: PATCH en vez de PUT)
    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun metodoNoPermitido(ex: HttpRequestMethodNotSupportedException) =
        respuesta(HttpStatus.METHOD_NOT_ALLOWED, "No se puede usar ${ex.method} en esta dirección")

    // 400: un dato de la dirección o del encabezado no es del tipo correcto (ej: /usuarios/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun tipoEquivocado(ex: MethodArgumentTypeMismatchException) =
        respuesta(HttpStatus.BAD_REQUEST, "El valor '${ex.value}' no es válido para ${ex.name}")

    // 415: el cuerpo no viene como JSON
    @ExceptionHandler(HttpMediaTypeNotSupportedException::class)
    fun formatoNoSoportado(ex: HttpMediaTypeNotSupportedException) =
        respuesta(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El cuerpo de la petición tiene que ser JSON")

    // 409: dos pedidos al mismo tiempo chocaron en MySQL (ej: doble toque en Guardar,
    // o dos admins creando un video a la vez y los dos quieren el id v31)
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun choque(ex: DataIntegrityViolationException): ResponseEntity<Map<String, Any>> {
        log.warn("Choque de datos en MySQL: {}", ex.mostSpecificCause.message)
        return respuesta(HttpStatus.CONFLICT, "Otro cambio se hizo al mismo tiempo. Actualiza e intenta de nuevo")
    }

    // 500: cualquier otro error. No se manda el detalle a la app, queda en el log
    @ExceptionHandler(Exception::class)
    fun general(ex: Exception): ResponseEntity<Map<String, Any>> {
        log.error("Error no controlado", ex)
        return respuesta(HttpStatus.INTERNAL_SERVER_ERROR, "Ha ocurrido un error en el servidor")
    }

    private fun respuesta(estado: HttpStatus, mensaje: String?): ResponseEntity<Map<String, Any>> =
        ResponseEntity.status(estado).body(mapOf("error" to (mensaje ?: estado.reasonPhrase)))
}
