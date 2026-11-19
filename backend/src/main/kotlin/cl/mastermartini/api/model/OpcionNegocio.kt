package cl.mastermartini.api.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

// A qué pregunta del Perfil de negocio pertenece cada opción
enum class GrupoOpcion { TIPO, TAMANO, INTERES }

// Una opción del Perfil de negocio, ej: TIPO "Panadería" o TAMANO "Grande"
@Entity
@Table(name = "opcion_negocio")
class OpcionNegocio(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var grupo: GrupoOpcion = GrupoOpcion.TIPO,

    @Column(nullable = false, length = 40)
    var valor: String = "",

    @Column(nullable = false)
    var orden: Int = 0
)
