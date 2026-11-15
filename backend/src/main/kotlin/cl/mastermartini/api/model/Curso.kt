package cl.mastermartini.api.model

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.OrderBy
import jakarta.persistence.Table

@Entity
@Table(name = "curso")
class Curso(
    @Id
    @Column(length = 10)
    var id: String = "",

    @Column(nullable = false, length = 150)
    var titulo: String = "",

    @Column(nullable = false, length = 60)
    var categoria: String = "",

    @Column(nullable = false)
    var descripcion: String = "",

    // Los videos del curso, en el orden en que se ven.
    // Si se saca un video de la lista o se borra el curso, se borra su fila en curso_video
    @OneToMany(mappedBy = "curso", cascade = [CascadeType.ALL], orphanRemoval = true)
    @OrderBy("orden ASC")
    var videos: MutableList<CursoVideo> = mutableListOf()
)

// Tabla intermedia entre curso y video
@Entity
@Table(name = "curso_video")
class CursoVideo(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "curso_id")
    var curso: Curso? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "video_id")
    var video: Video? = null,

    @Column(nullable = false)
    var orden: Int = 0
)
