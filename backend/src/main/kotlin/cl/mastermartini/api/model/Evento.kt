package cl.mastermartini.api.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate

// Taller o demostración a la que alguien se puede inscribir
@Entity
@Table(name = "evento")
class Evento(
    @Id
    @Column(length = 40)
    var id: String = "",

    @Column(nullable = false, length = 150)
    var titulo: String = "",

    // Texto que muestra la app, ej: "15 dic - Presencial - Centro Técnico"
    @Column(nullable = false)
    var detalle: String = "",

    @Column(nullable = false)
    var fecha: LocalDate = LocalDate.now(),

    @Column(nullable = false)
    var cupos: Int = 0
)
