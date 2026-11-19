package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.CategoriaResponseDTO
import cl.mastermartini.api.dto.OpcionesNegocioResponseDTO
import cl.mastermartini.api.service.CatalogoService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Catálogo", description = "Listas que usa la app: categorías y opciones del perfil de negocio")
class CatalogoController(private val catalogoService: CatalogoService) {

    @GetMapping("/categorias")
    @Operation(summary = "Listar categorías", description = "En el orden en que se muestran los filtros de Inicio")
    @ApiResponse(responseCode = "200", description = "Listado de categorías")
    fun categorias(): ResponseEntity<List<CategoriaResponseDTO>> = ResponseEntity.ok(catalogoService.listarCategorias())

    @GetMapping("/opciones-negocio")
    @Operation(summary = "Opciones del perfil de negocio", description = "Tipos de negocio, tamaños e intereses")
    @ApiResponse(responseCode = "200", description = "Opciones de cada pregunta")
    fun opcionesNegocio(): ResponseEntity<OpcionesNegocioResponseDTO> = ResponseEntity.ok(catalogoService.opcionesNegocio())
}
