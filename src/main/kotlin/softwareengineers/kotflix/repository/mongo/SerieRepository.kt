package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

@Repository
interface SerieRepository : MongoRepository<Serie, ObjectId> {

        // Search series by title
        @Query("{ 'title': { \$regex: ?0, \$options: 'i' } }") // Query to search series by title
        fun findByTitleContains(title: String): List<Serie>

        // Search series by release date
        fun findByReleaseDate(releaseDate: LocalDate): List<Serie>

        // Search series by genre
        @Query("{ 'genre': { \$in: ?0 } }")
        fun findByGenre(genres: List<Genre>): List<Serie>

        // Endpoints usage examples:
        // GET /series/searchByGenre?genres=Action,Drama
        // GET /series/searchByTitle?title=nar
}