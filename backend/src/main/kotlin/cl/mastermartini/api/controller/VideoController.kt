package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.VideoRequestDTO
import cl.mastermartini.api.dto.VideoResponseDTO
import cl.mastermartini.api.service.VideoService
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
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/videos")
@Tag(name = "Videos", description = "Recetas y técnicas del canal de Master Martini")
class VideoController(
    private val videoService: VideoService,
    private val permisoService: PermisoService
) {

    // Siempre 200, aunque la lista venga vacía: con 204 Retrofit no recibe la lista
    @GetMapping
    @Operation(summary = "Listar videos", description = "Se puede filtrar por categoría y por texto en el título o el insumo")
    @ApiResponse(responseCode = "200", description = "Listado de videos")
    fun listar(
        @Parameter(description = "Ej: Gelatería") @RequestParam(required = false) categoria: String?,
        @Parameter(description = "Texto a buscar, ej: chocolate") @RequestParam(required = false) q: String?
    ): ResponseEntity<List<VideoResponseDTO>> = ResponseEntity.ok(videoService.listar(categoria, q))

    @GetMapping("/{id}")
    @Operation(summary = "Buscar video por id")
    @ApiResponse(responseCode = "200", description = "Video encontrado")
    @ApiResponse(responseCode = "404", description = "El video no existe")
    fun buscarPorId(
        @Parameter(description = "Ej: v01") @PathVariable id: String
    ): ResponseEntity<VideoResponseDTO> = ResponseEntity.ok(videoService.buscarPorId(id))

    // Desde aquí son para el admin: cada uno revisa primero que la cuenta del encabezado X-Usuario-Id sea ADMIN

    @PostMapping
    @Operation(summary = "Agregar video (admin)", description = "El id lo pone el servidor, siguiendo la numeración (v31, v32...)")
    @ApiResponse(responseCode = "201", description = "Video creado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun crear(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Valid @RequestBody dto: VideoRequestDTO
    ): ResponseEntity<VideoResponseDTO> {
        permisoService.revisarAdmin(adminId)
        return ResponseEntity.status(HttpStatus.CREATED).body(videoService.crear(dto))
    }

    @PutMapping("/{id}")
    @Operation(summary = "Editar video (admin)")
    @ApiResponse(responseCode = "200", description = "Video actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El video no existe")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun actualizar(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Parameter(description = "Ej: v01") @PathVariable id: String,
        @Valid @RequestBody dto: VideoRequestDTO
    ): ResponseEntity<VideoResponseDTO> {
        permisoService.revisarAdmin(adminId)
        return ResponseEntity.ok(videoService.actualizar(id, dto))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar video (admin)", description = "También lo saca de los cursos, guardados y vistos donde estaba")
    @ApiResponse(responseCode = "204", description = "Video borrado")
    @ApiResponse(responseCode = "404", description = "El video no existe")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun eliminar(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Parameter(description = "Ej: v01") @PathVariable id: String
    ): ResponseEntity<Void> {
        permisoService.revisarAdmin(adminId)
        videoService.eliminar(id)
        return ResponseEntity.noContent().build()
    }
}
