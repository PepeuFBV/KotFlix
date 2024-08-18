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
    // Nessa classe você não encontrará tratamento de exceções com try_cath porque a classe GlobalExceptionHandler trata todas as possíveis
    // exceções que podem ser lançadas nesse controller (IllegalArgumentException)

    // Buscar filmes por título
    @GetMapping("/title/{title}")
    fun findMoviesByTitle(@PathVariable title: String): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findMoviesByTitle(title)
        return ResponseEntity.ok(movies)
    }

    // Buscar filmes por gênero
    @GetMapping("/genre/{genre}")
    fun findMoviesByGenre(@PathVariable genre: Genre): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findMoviesByGenre(genre)
        return ResponseEntity.ok(movies)
    }

    // Buscar filmes por data de lançamento
    @GetMapping("/releaseDate/{releaseDate}")
    fun findMoviesByReleaseDate(@PathVariable releaseDate: String): ResponseEntity<List<MovieResponseDTO>> {
        val date = LocalDate.parse(releaseDate)
        val movies = movieService.findMoviesByReleaseDate(date)
        return ResponseEntity.ok(movies)
    }

    // Buscar filmes por ID
    @GetMapping("/{id}")
    fun findMovieById(@PathVariable id: String): ResponseEntity<MovieResponseDTO> {
        val objectId = ObjectId(id)
        val movie = movieService.findMovieById(objectId)

        // Se o movie encontrado não é null entra no bloco let e envia uma reposta HTTP 200 e o objeto se não...
        // 404 not found
        return movie?.let { ResponseEntity.ok(it) } ?: ResponseEntity.notFound().build()
    }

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