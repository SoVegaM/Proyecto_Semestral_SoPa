package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.EventoRequestDTO
import cl.mastermartini.api.dto.EventoResponseDTO
import cl.mastermartini.api.dto.InscripcionResponseDTO
import cl.mastermartini.api.service.EventoService
import cl.mastermartini.api.service.InscripcionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/eventos")
@Tag(name = "Eventos", description = "Talleres y demostraciones")
class EventoController(
    private val eventoService: EventoService,
    private val inscripcionService: InscripcionService
) {

    @GetMapping
    @Operation(summary = "Listar eventos", description = "Ordenados por fecha, con los cupos disponibles")
    @ApiResponse(responseCode = "200", description = "Listado de eventos")
    fun listar(): ResponseEntity<List<EventoResponseDTO>> = ResponseEntity.ok(eventoService.listar())

    @GetMapping("/{id}")
    @Operation(summary = "Buscar evento por id")
    @ApiResponse(responseCode = "200", description = "Evento encontrado")
    @ApiResponse(responseCode = "404", description = "El evento no existe")
    fun buscarPorId(
        @Parameter(description = "Ej: taller_templado") @PathVariable id: String
    ): ResponseEntity<EventoResponseDTO> = ResponseEntity.ok(eventoService.buscarPorId(id))

    // Desde aquí son para el admin. Pendiente: revisar en el servidor que quien llama sea admin

    @PostMapping
    @Operation(summary = "Agregar evento (admin)", description = "El id se arma con el título, ej: taller_de_masas")
    @ApiResponse(responseCode = "201", description = "Evento creado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    fun crear(@Valid @RequestBody dto: EventoRequestDTO): ResponseEntity<EventoResponseDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(eventoService.crear(dto))

    @PutMapping("/{id}")
    @Operation(summary = "Editar evento (admin)")
    @ApiResponse(responseCode = "200", description = "Evento actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El evento no existe")
    @ApiResponse(responseCode = "409", description = "Los cupos quedarían por debajo de los inscritos")
    fun actualizar(
        @Parameter(description = "Ej: taller_templado") @PathVariable id: String,
        @Valid @RequestBody dto: EventoRequestDTO
    ): ResponseEntity<EventoResponseDTO> = ResponseEntity.ok(eventoService.actualizar(id, dto))

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar evento (admin)", description = "También borra sus inscripciones")
    @ApiResponse(responseCode = "204", description = "Evento borrado")
    @ApiResponse(responseCode = "404", description = "El evento no existe")
    fun eliminar(@Parameter(description = "Ej: taller_templado") @PathVariable id: String): ResponseEntity<Void> {
        eventoService.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{id}/inscripciones")
    @Operation(summary = "Ver inscritos (admin)", description = "Quiénes se inscribieron, con nombre y correo")
    @ApiResponse(responseCode = "200", description = "Listado de inscritos")
    @ApiResponse(responseCode = "404", description = "El evento no existe")
    fun inscritos(
        @Parameter(description = "Ej: taller_templado") @PathVariable id: String
    ): ResponseEntity<List<InscripcionResponseDTO>> = ResponseEntity.ok(inscripcionService.listarPorEvento(id))
}
