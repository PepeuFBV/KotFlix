package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import softwareengineers.kotflix.model.entity.mongo.Movie
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

interface MovieRepository : MongoRepository<Movie, ObjectId> {

    // Search movies by title
    // { 'title': { \$regex: ?0, \$options: 'i' } }
    // title: is the field we want to search
    // \$regex: is a MongoDB operator that allows searching by regular expressions
    // ?0: is the first parameter passed to the findByTitleContains method
    // \$options: 'i' is an option that makes the search case-insensitive, i.e., it does not differentiate between uppercase and lowercase
    // The findByTitleContains method receives a string and returns a list of movies that contain the string in the title
    @Query("{ 'title': { \$regex: ?0, \$options: 'i' } }")
    fun findByTitleContains(title: String): List<Movie>

    // Method for searching movies by release date (if needed)
    fun findByReleaseDate(releaseDate: LocalDate): List<Movie>

    // Query to search movies by genre
    // { 'genre': { \$in: ?0 } }
    // genre: is the field we want to search
    // \$in: is a MongoDB operator that checks if the field is contained in a list
    // ?0: is the first parameter passed to the findByGenre method
    // The findByGenre method receives a list of genres and returns a list of movies that contain at least one of the genres in the list
    @Query("{ 'genre': { \$in: ?0 } }")
    fun findByGenre(genres: List<Genre>): List<Movie>

    // Endpoints usage examples:
    // GET /series/searchByGenre?genres=Action,Drama
    // GET /series/searchByTitle?title=nar
}