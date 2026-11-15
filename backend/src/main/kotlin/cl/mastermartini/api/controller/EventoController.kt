package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.EventoResponseDTO
import cl.mastermartini.api.service.EventoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/eventos")
@Tag(name = "Eventos", description = "Talleres y demostraciones")
class EventoController(private val eventoService: EventoService) {

    @GetMapping
    @Operation(summary = "Listar eventos", description = "Ordenados por fecha, con los cupos disponibles")
    @ApiResponse(responseCode = "200", description = "Listado de eventos")
    fun listar(): ResponseEntity<List<EventoResponseDTO>> = ResponseEntity.ok(eventoService.listar())
}
