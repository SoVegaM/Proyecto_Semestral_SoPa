package cl.mastermartini.api.model

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import java.time.LocalDateTime

// ADMIN ve la pantalla de Administración en la app
enum class Rol { CLIENTE, ADMIN }

@Entity
@Table(name = "usuario")
class Usuario(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @Column(nullable = false, length = 80)
    var nombre: String = "",

    // Se guarda en minúscula, así "Ana@Correo.cl" y "ana@correo.cl" son la misma cuenta
    @Column(nullable = false, unique = true, length = 120)
    var correo: String = "",

    // Por ahora sin encriptar, después se cambia a BCrypt
    @Column(nullable = false, length = 100)
    var clave: String = "",

    // Perfil de negocio (vista 3), queda vacío hasta que lo completen
    @Column(length = 40)
    var tipoNegocio: String? = null,

    @Column(length = 40)
    var tamanoNegocio: String? = null,

    @Column(length = 200)
    var detalleNegocio: String? = null,

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_interes", joinColumns = [JoinColumn(name = "usuario_id")])
    @Column(name = "interes", length = 30)
    var intereses: MutableSet<String> = mutableSetOf(),

    @Column(nullable = false)
    var fechaRegistro: LocalDateTime = LocalDateTime.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var rol: Rol = Rol.CLIENTE
)
