package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.InscripcionRequestDTO
import cl.mastermartini.api.dto.InscripcionResponseDTO
import cl.mastermartini.api.service.InscripcionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/inscripciones")
@Tag(name = "Inscripciones", description = "Inscribirse a un evento o cancelar")
class InscripcionController(private val inscripcionService: InscripcionService) {

    @PostMapping
    @Operation(summary = "Inscribirse a un evento")
    @ApiResponse(responseCode = "201", description = "Inscripción creada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El usuario o el evento no existe")
    @ApiResponse(responseCode = "409", description = "Ya estaba inscrito o no quedan cupos")
    fun inscribir(@Valid @RequestBody dto: InscripcionRequestDTO): ResponseEntity<InscripcionResponseDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(inscripcionService.inscribir(dto))

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancelar inscripción")
    @ApiResponse(responseCode = "204", description = "Inscripción cancelada")
    @ApiResponse(responseCode = "404", description = "La inscripción no existe")
    fun cancelar(
        @Parameter(description = "Id de la inscripción") @PathVariable id: Long
    ): ResponseEntity<Void> {
        inscripcionService.cancelar(id)
        return ResponseEntity.noContent().build()
    }
}
