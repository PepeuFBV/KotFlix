package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import softwareengineers.kotflix.model.entity.mongo.Movie
import org.springframework.data.mongodb.repository.MongoRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

interface MovieRepository : MongoRepository<Movie, ObjectId> {

    // method to find movies by title
    fun findByTitle(title: String): List<Movie>

    // method to find movies by genre
    fun findByGenre(genre: Genre): List<Movie>

    // method to find movies by release date
    fun findByReleaseDate(releaseDate: LocalDate): List<Movie>

    // If more complex searches are needed, use the @Query annotation
}