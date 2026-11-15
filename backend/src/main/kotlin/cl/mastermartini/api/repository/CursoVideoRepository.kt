package cl.mastermartini.api.repository

import cl.mastermartini.api.model.CursoVideo
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface CursoVideoRepository : JpaRepository<CursoVideo, Long> {
    // Al borrar un video se saca de todos los cursos donde estaba
    fun deleteByVideo_Id(videoId: String)
}
