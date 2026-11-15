package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.CursoResponseDTO
import cl.mastermartini.api.service.CursoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/cursos")
@Tag(name = "Cursos", description = "Cursos de Escuela Única")
class CursoController(private val cursoService: CursoService) {

    @GetMapping
    @Operation(summary = "Listar cursos", description = "Cada curso trae los ids de sus videos en orden")
    @ApiResponse(responseCode = "200", description = "Listado de cursos")
    fun listar(): ResponseEntity<List<CursoResponseDTO>> = ResponseEntity.ok(cursoService.listar())

    @GetMapping("/{id}")
    @Operation(summary = "Buscar curso por id")
    @ApiResponse(responseCode = "200", description = "Curso encontrado")
    @ApiResponse(responseCode = "404", description = "El curso no existe")
    fun buscarPorId(
        @Parameter(description = "Ej: c1") @PathVariable id: String
    ): ResponseEntity<CursoResponseDTO> = ResponseEntity.ok(cursoService.buscarPorId(id))
}
