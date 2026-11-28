package cl.mastermartini.api.controller

import cl.mastermartini.api.dto.InscripcionResponseDTO
import cl.mastermartini.api.dto.LoginRequestDTO
import cl.mastermartini.api.dto.PerfilRequestDTO
import cl.mastermartini.api.dto.RegistroRequestDTO
import cl.mastermartini.api.dto.RolRequestDTO
import cl.mastermartini.api.dto.UsuarioResponseDTO
import cl.mastermartini.api.service.InscripcionService
import cl.mastermartini.api.service.UsuarioService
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
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Registro, ingreso y perfil")
class UsuarioController(
    private val usuarioService: UsuarioService,
    private val inscripcionService: InscripcionService,
    private val permisoService: PermisoService
) {

    @PostMapping
    @Operation(summary = "Registrar usuario", description = "Crea la cuenta desde la vista de Ingreso y registro")
    @ApiResponse(responseCode = "201", description = "Cuenta creada")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "409", description = "Ya existe una cuenta con ese correo")
    fun registrar(@Valid @RequestBody dto: RegistroRequestDTO): ResponseEntity<UsuarioResponseDTO> =
        ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrar(dto))

    @PostMapping("/login")
    @Operation(summary = "Ingresar", description = "Revisa el correo y la contraseña")
    @ApiResponse(responseCode = "200", description = "Ingreso correcto")
    @ApiResponse(responseCode = "401", description = "Correo o contraseña incorrectos")
    fun ingresar(@Valid @RequestBody dto: LoginRequestDTO): ResponseEntity<UsuarioResponseDTO> =
        ResponseEntity.ok(usuarioService.ingresar(dto))

    @GetMapping("/{id}")
    @Operation(summary = "Ver perfil")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    fun buscarPorId(
        @Parameter(description = "Id del usuario") @PathVariable id: Long
    ): ResponseEntity<UsuarioResponseDTO> = ResponseEntity.ok(usuarioService.buscarPorId(id))

    @PutMapping("/{id}")
    @Operation(summary = "Editar perfil", description = "Nombre y datos del perfil de negocio")
    @ApiResponse(responseCode = "200", description = "Perfil actualizado")
    @ApiResponse(responseCode = "400", description = "Datos no válidos")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    fun actualizarPerfil(
        @Parameter(description = "Id del usuario") @PathVariable id: Long,
        @Valid @RequestBody dto: PerfilRequestDTO
    ): ResponseEntity<UsuarioResponseDTO> = ResponseEntity.ok(usuarioService.actualizarPerfil(id, dto))

    // Desde aquí son para el admin: cada uno revisa primero que la cuenta del encabezado X-Usuario-Id sea ADMIN

    @GetMapping
    @Operation(summary = "Listar usuarios (admin)")
    @ApiResponse(responseCode = "200", description = "Listado de usuarios")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun listar(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?
    ): ResponseEntity<List<UsuarioResponseDTO>> {
        permisoService.revisarAdmin(adminId)
        return ResponseEntity.ok(usuarioService.listar())
    }

    @PutMapping("/{id}/rol")
    @Operation(summary = "Cambiar rol (admin)", description = "CLIENTE o ADMIN")
    @ApiResponse(responseCode = "200", description = "Rol cambiado")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    @ApiResponse(responseCode = "409", description = "Es el último administrador")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun cambiarRol(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Parameter(description = "Id del usuario") @PathVariable id: Long,
        @Valid @RequestBody dto: RolRequestDTO
    ): ResponseEntity<UsuarioResponseDTO> {
        permisoService.revisarAdmin(adminId)
        return ResponseEntity.ok(usuarioService.cambiarRol(id, dto))
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Borrar usuario (admin)", description = "También borra sus inscripciones")
    @ApiResponse(responseCode = "204", description = "Usuario borrado")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    @ApiResponse(responseCode = "409", description = "Es el último administrador")
    @ApiResponse(responseCode = "401", description = "No se mandó la cuenta o no existe")
    @ApiResponse(responseCode = "403", description = "La cuenta no es ADMIN")
    fun eliminar(
        @Parameter(description = DESCRIPCION_ADMIN) @RequestHeader(ENCABEZADO_USUARIO, required = false) adminId: Long?,
        @Parameter(description = "Id del usuario") @PathVariable id: Long
    ): ResponseEntity<Void> {
        permisoService.revisarAdmin(adminId)
        usuarioService.eliminar(id)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/{id}/inscripciones")
    @Operation(summary = "Ver inscripciones del usuario", description = "Eventos a los que se inscribió, el más nuevo primero")
    @ApiResponse(responseCode = "200", description = "Listado de inscripciones")
    @ApiResponse(responseCode = "404", description = "El usuario no existe")
    fun inscripciones(
        @Parameter(description = "Id del usuario") @PathVariable id: Long
    ): ResponseEntity<List<InscripcionResponseDTO>> = ResponseEntity.ok(inscripcionService.listarPorUsuario(id))
}
