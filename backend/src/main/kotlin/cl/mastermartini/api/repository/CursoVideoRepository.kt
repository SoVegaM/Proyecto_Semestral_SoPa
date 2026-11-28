package cl.mastermartini.api.repository

import cl.mastermartini.api.model.CursoVideo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CursoVideoRepository : JpaRepository<CursoVideo, Long> {
    // Al borrar un video se saca de todos los cursos donde estaba
    fun deleteByVideo_Id(videoId: String)

    // En qué cursos está un video, y los videos de un curso en su orden
    fun findByVideo_Id(videoId: String): List<CursoVideo>
    fun findByCurso_IdOrderByOrdenAsc(cursoId: String): List<CursoVideo>
    fun countByCurso_Id(cursoId: String): Long
}
