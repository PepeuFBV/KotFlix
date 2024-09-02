package softwareengineers.kotflix.controller

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.MovieResponseDTO
import softwareengineers.kotflix.service.MovieService
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

@RestController
@RequestMapping("/api/movies")
class MovieController @Autowired constructor(
    private val movieService: MovieService
) {

    // The class GlobalExceptionHandler is responsible for handling all exceptions that can be thrown in this controller
    // (IllegalArgumentException)

    // Search movies by title
    @GetMapping("/title/{title}")
    fun findMoviesByTitle(@PathVariable title: String): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findMoviesByTitle(title)
        return ResponseEntity.ok(movies)
    }

    // Search movies by genre
    @GetMapping("/genre/{genre}")
    fun findMoviesByGenre(@PathVariable genre: Genre): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findMoviesByGenre(genre)
        return ResponseEntity.ok(movies)
    }

    // Search movies by release date
    @GetMapping("/releaseDate/{releaseDate}")
    fun findMoviesByReleaseDate(@PathVariable releaseDate: String): ResponseEntity<List<MovieResponseDTO>> {
        val date = LocalDate.parse(releaseDate)
        val movies = movieService.findMoviesByReleaseDate(date)
        return ResponseEntity.ok(movies)
    }

    // Search movies by director
    @GetMapping("/{id}")
    fun findMovieById(@PathVariable id: String): ResponseEntity<MovieResponseDTO> {
        val objectId = ObjectId(id)
        val movie = movieService.findMovieById(objectId)

        // If movie isn't null, it enters the let block and returns a HTTP 200 response with the object, otherwise, 404 not found
        return movie?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()
    }

    // Get all movies
    @GetMapping
    fun getAllMovies(): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findAllMovies()
        return if (movies.isEmpty()) {
            ResponseEntity.notFound().build()
        } else {
            ResponseEntity.ok(movies)
        }
    }
}