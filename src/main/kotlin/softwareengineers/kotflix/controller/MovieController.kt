package softwareengineers.kotflix.controller

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.MovieResponseDTO
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.service.MovieService
import java.time.LocalDate
import java.time.format.DateTimeParseException

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/movies")
class MovieController @Autowired constructor(
    private val movieService: MovieService,
) {

    // The class GlobalExceptionHandler is responsible for handling all exceptions that can be thrown in this controller
    // (IllegalArgumentException)
    // Search movies by title with regex functions
    @GetMapping("/title/{title}")
    fun findByTitle(@PathVariable title: String,
                    @PathVariable token : UserDTO.RequestToken): ResponseEntity<List<MovieResponseDTO>> {
        if (title.isBlank()) { // Verifica se o título é vazio
            return ResponseEntity.badRequest().body(emptyList())
        }

        val movies = movieService.findMoviesByTitle(title, token) // Busca os filmes

        return if (movies.isEmpty()) { // Verifica se a lista de filmes está vazia
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        }else {
            ResponseEntity.ok(movies)
        }
    }

    // Search movies by genre
    @GetMapping("/genre/{token}")
    fun findByGenre(@RequestParam(value = "genres") genres: List<String>,
                    @PathVariable token: UserDTO.RequestToken): ResponseEntity<List<MovieResponseDTO>> {
        if (genres.isEmpty()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val movies = movieService.findMoviesByGenre(genres, token)

        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    // Search movies by releaseDate, the format is 'yyyy-MM-dd'
    @GetMapping("/releaseDate/{releaseDate}/{token}")
    fun findByReleaseDate(@PathVariable releaseDate: String,
                          @PathVariable token: UserDTO.RequestToken): ResponseEntity<List<MovieResponseDTO>> {
        return try {
            val parsedDate = LocalDate.parse(releaseDate) // Tenta converter a string para LocalDate
            if (parsedDate.isAfter(LocalDate.now())) { // Verifica se a data é no futuro
                ResponseEntity.badRequest().body(emptyList()) // Retorna erro 400 se a data estiver no futuro
            } else {
                val series = movieService.findMoviesByReleaseYear(parsedDate, token) // Busca as séries
                if (series.isEmpty()) { // Verifica se a lista de séries está vazia
                    ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
                } else {
                    ResponseEntity.ok(series) // Retorna sucesso 200 com a lista de séries
                }
            }
        } catch (e: DateTimeParseException) { // Captura erro de parsing
            ResponseEntity.badRequest().body(emptyList()) // Retorna erro 400 se a data estiver em formato inválido
        }
    }

    // Método que busca os filmes mais recentes, tipo, os filmes que foram lancados recentemente
    // Método deve usar a data de lançamento para buscar os filmes mais recentes
    @GetMapping("/recentMovies/{token}")
    fun findRecentMovies(@PathVariable token: UserDTO.RequestToken): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findRecentMovies(token)
        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    // Método que busca os 20 filmes com os maiores scores
    @GetMapping("/topMovies/{number}/{token}")
    fun findTopMoviesByScore(@PathVariable number: Int,
                               @PathVariable token: UserDTO.RequestToken): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findTopMoviesByScore(number, token)
        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    // Search movies by id, the expected format is a hexadecimal string composed by 24 characters
    // Expected format for id is a hexadecimal string of 24 characters Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/{id}")
    fun findById(@PathVariable id: String): ResponseEntity<MovieResponseDTO> {
        return try {
            val objectId = ObjectId(id)
            val movie = movieService.findMovieById(objectId)
            if (movie != null) {
                ResponseEntity.ok(movie)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // If movie not found, return 404
            }
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build() // If id isn't valid, return 400
        }
    }

    // Search all movies
    @GetMapping("/{token}")
    fun findAll(@PathVariable token: UserDTO.RequestToken): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findAllMovies(token)
        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    @GetMapping("/random")
    fun getRandom(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<MovieResponseDTO> {
        val movie = movieService.getRandomMovie(jwt.subject)
        return ResponseEntity.ok(movie)
    }

    // debug method to save a list of movies sent by the user
    @PostMapping("/save_all")
    fun saveAll(@RequestBody movies: List<MovieResponseDTO>): ResponseEntity<Void> {
        try {
            movieService.saveAllMovies(movies)
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build()
        }
        return ResponseEntity.ok().build()
    }

    // debug method to delete all movies from the database
    @DeleteMapping("/delete_all")
    fun deleteAll(): ResponseEntity<Void> {
        movieService.deleteAllMovies()
        return ResponseEntity.ok().build()
    }
}