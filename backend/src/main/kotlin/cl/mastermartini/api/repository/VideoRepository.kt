package cl.mastermartini.api.repository

import cl.mastermartini.api.model.Video
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface VideoRepository : JpaRepository<Video, String> {

    // Los dos filtros son opcionales. MySQL no distingue tildes, así "gratin" encuentra "Gratín".
    // ESCAPE '!': el servicio pone ! delante de % y _ para que se busquen como letras y no como comodines
    @Query(
        """
        SELECT v FROM Video v
        WHERE (:categoria IS NULL OR v.categoria = :categoria)
          AND (:texto IS NULL
               OR LOWER(v.titulo) LIKE LOWER(CONCAT('%', :texto, '%')) ESCAPE '!'
               OR LOWER(v.producto) LIKE LOWER(CONCAT('%', :texto, '%')) ESCAPE '!')
        ORDER BY v.id
        """
    )
    fun buscar(@Param("categoria") categoria: String?, @Param("texto") texto: String?): List<Video>
}
