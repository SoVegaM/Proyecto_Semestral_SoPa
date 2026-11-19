package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.GuardadoResponseDTO
import cl.mastermartini.api.dto.NotaRequestDTO
import cl.mastermartini.api.dto.VideoUsuarioRequestDTO
import cl.mastermartini.api.dto.VistoResponseDTO
import cl.mastermartini.api.service.GuardadoService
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

// Lo que cada cuenta guarda y ve. Como en YouTube, depende de la cuenta y no del celular
@RestController
@RequestMapping("/api/v1/usuarios/{usuarioId}")
@Tag(name = "Guardados y vistos", description = "Mis guardados (con nota) y videos vistos de cada cuenta")
class GuardadoController(private val guardadoService: GuardadoService) {

    @GetMapping("/guardados")
    @Operation(summary = "Mis guardados", description = "El más nuevo primero")
    @ApiResponse(responseCode = "200", description = "Listado de guardados")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    fun guardados(
        @Parameter(description = "Id del usuario") @PathVariable usuarioId: Long
    ): ResponseEntity<List<GuardadoResponseDTO>> = ResponseEntity.ok(guardadoService.listarGuardados(usuarioId))

    @PostMapping("/guardados")
    @Operation(summary = "Guardar video")
    @ApiResponse(responseCode = "201", description = "Video guardado")
    @ApiResponse(responseCode = "404", description = "El usuario o el video no existe")
    @ApiResponse(responseCode = "409", description = "Ya estaba guardado")
    fun guardar(
        @Parameter(description = "Id del usuario") @PathVariable usuarioId: Long,
        @Valid @RequestBody dto: VideoUsuarioRequestDTO
    ): ResponseEntity<GuardadoResponseDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(guardadoService.guardar(usuarioId, dto.videoId))

    @PutMapping("/guardados/{videoId}")
    @Operation(summary = "Editar nota de un guardado", description = "Vacía para borrar la nota")
    @ApiResponse(responseCode = "200", description = "Nota guardada")
    @ApiResponse(responseCode = "400", description = "La nota es muy larga")
    @ApiResponse(responseCode = "404", description = "El video no está en sus guardados")
    fun editarNota(
        @Parameter(description = "Id del usuario") @PathVariable usuarioId: Long,
        @Parameter(description = "Ej: v01") @PathVariable videoId: String,
        @Valid @RequestBody dto: NotaRequestDTO
    ): ResponseEntity<GuardadoResponseDTO> = ResponseEntity.ok(guardadoService.editarNota(usuarioId, videoId, dto))

    @DeleteMapping("/guardados/{videoId}")
    @Operation(summary = "Quitar de guardados")
    @ApiResponse(responseCode = "204", description = "Quitado")
    @ApiResponse(responseCode = "404", description = "El video no está en sus guardados")
    fun quitar(
        @Parameter(description = "Id del usuario") @PathVariable usuarioId: Long,
        @Parameter(description = "Ej: v01") @PathVariable videoId: String
    ): ResponseEntity<Void> {
        guardadoService.quitar(usuarioId, videoId)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/vistos")
    @Operation(summary = "Videos vistos", description = "El último visto primero, para Seguir viendo y el progreso de los cursos")
    @ApiResponse(responseCode = "200", description = "Listado de vistos")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    fun vistos(
        @Parameter(description = "Id del usuario") @PathVariable usuarioId: Long
    ): ResponseEntity<List<VistoResponseDTO>> = ResponseEntity.ok(guardadoService.listarVistos(usuarioId))

    @PostMapping("/vistos")
    @Operation(summary = "Marcar video como visto", description = "Si ya estaba visto, actualiza la fecha")
    @ApiResponse(responseCode = "200", description = "Marcado como visto")
    @ApiResponse(responseCode = "404", description = "El usuario o el video no existe")
    fun marcarVisto(
        @Parameter(description = "Id del usuario") @PathVariable usuarioId: Long,
        @Valid @RequestBody dto: VideoUsuarioRequestDTO
    ): ResponseEntity<VistoResponseDTO> = ResponseEntity.ok(guardadoService.marcarVisto(usuarioId, dto.videoId))
}
