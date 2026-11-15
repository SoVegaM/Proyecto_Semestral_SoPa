package cl.mastermartini.api.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table

// Receta = una preparación. Técnica = video de cómo usar un insumo
enum class TipoContenido { RECETA, TECNICA }

@Entity
@Table(name = "video")
class Video(
    @Id
    @Column(length = 10)
    var id: String = "",

    @Column(nullable = false, length = 150)
    var titulo: String = "",

    @Column(nullable = false)
    var descripcion: String = "",

    @Column(nullable = false, length = 10)
    var duracion: String = "",

    @Column(nullable = false, length = 60)
    var categoria: String = "",

    // Insumo Master Martini que se usa en el video
    @Column(nullable = false, length = 100)
    var producto: String = "",

    @Column(nullable = false, length = 20)
    var youtubeVideoId: String = "",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var tipo: TipoContenido = TipoContenido.RECETA
)
