package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.CursoRequestDTO
import cl.mastermartini.api.dto.CursoResponseDTO
import cl.mastermartini.api.service.CursoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import cl.mastermartini.api.service.DESCRIPCION_ADMIN
import cl.mastermartini.api.service.ENCABEZADO_USUARIO
import cl.mastermartini.api.service.PermisoService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/cursos")
@Tag(name = "Cursos", description = "Cursos de Escuela Única")
class CursoController(
    private val cursoService: CursoService,
    private val permisoService: PermisoService
) {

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

    // Desde aquí son para el admin: cada uno revisa primero que la cuenta del encabezado X-Usuario-Id sea ADMIN

    @PostMapping
    @Operation(summary = "Agregar curso (admin)", description = "Los videoIds van en el orden en que se ven")
    @ApiResponse(responseCode = "201", description = "Curso creado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos o algún video no existe")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun crear(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Valid @RequestBody dto: CursoRequestDTO
    ): ResponseEntity<CursoResponseDTO> {
        permisoService.revisarAdmin(adminId)
        return ResponseEntity.status(HttpStatus.CREATED).body(cursoService.crear(dto))
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar curso (admin)", description = "Reemplaza los datos y la lista de videos")
    @ApiResponse(responseCode = "200", description = "Curso actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos o algún video no existe")
    @ApiResponse(responseCode = "404", description = "El curso no existe")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun actualizar(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Parameter(description = "Ej: c1") @PathVariable id: String,
        @Valid @RequestBody dto: CursoRequestDTO
    ): ResponseEntity<CursoResponseDTO> {
        permisoService.revisarAdmin(adminId)
        return ResponseEntity.ok(cursoService.actualizar(id, dto))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar curso (admin)", description = "Los videos del curso no se borran")
    @ApiResponse(responseCode = "204", description = "Curso borrado")
    @ApiResponse(responseCode = "404", description = "El curso no existe")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun eliminar(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Parameter(description = "Ej: c1") @PathVariable id: String
    ): ResponseEntity<Void> {
        permisoService.revisarAdmin(adminId)
        cursoService.eliminar(id)
        return ResponseEntity.noContent().build()
    }
}
