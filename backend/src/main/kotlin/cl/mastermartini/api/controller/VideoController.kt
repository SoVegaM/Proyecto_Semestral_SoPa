package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.VideoResponseDTO
import cl.mastermartini.api.service.VideoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/videos")
@Tag(name = "Videos", description = "Recetas y técnicas del canal de Master Martini")
class VideoController(private val videoService: VideoService) {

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
}
