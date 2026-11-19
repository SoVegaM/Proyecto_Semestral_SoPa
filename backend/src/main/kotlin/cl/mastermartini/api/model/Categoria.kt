package cl.mastermartini.api.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

// Categoría de los videos, ej: Gelatería
@Entity
@Table(name = "categoria")
class Categoria(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Int? = null,

    @Column(nullable = false, unique = true, length = 60)
    var nombre: String = "",

    // Orden en que se muestran los filtros
    @Column(nullable = false)
    var orden: Int = 0
)
