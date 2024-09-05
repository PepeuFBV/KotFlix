package softwareengineers.kotflix.repository.mongo

// importes
//---------------------------------------------------------------------------------------------------------

import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

//---------------------------------------------------------------------------------------------------------

@Repository
interface SerieRepository : MongoRepository<Serie, ObjectId> {

        // método para buscar séries pelo título
        @Query("{ 'title': { \$regex: ?0, \$options: 'i' } }") // Query para buscar séries pelo título
        fun findByTitleContains(title: String): List<Serie> // Retorna uma lista de séries que contêm a string no título

        // métodos para buscar séries por data de lançamento (caso precise)
        fun findByReleaseDate(releaseDate: LocalDate): List<Serie>

        @Query("{ 'genre': { \$in: ?0 } }") // Query para buscar séries por gênero
        fun findByGenre(genres: List<Genre>): List<Serie>

        //---------------------------------------------------------------------------------------------------------

        // GET /series/searchByGenre?genres=Action,Drama

        // GET /series/searchByTitle?title=nar
}