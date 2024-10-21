package softwareengineers.kotflix.controller

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.MovieResponseDTO
import softwareengineers.kotflix.service.MovieService
import softwareengineers.kotflix.service.UserService
import java.time.LocalDate
import java.time.format.DateTimeParseException

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/movies")
class MovieController @Autowired constructor(
    private val movieService: MovieService,
    private val userService: UserService
) {
    // The class GlobalExceptionHandler is responsible for handling all exceptions that can be thrown in this controller
    // (IllegalArgumentException)
    // Search movies by title with regex functions
    @GetMapping("/title/{title}")
    fun findByTitle(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable title: String,
    ): ResponseEntity<List<MovieResponseDTO>> {
        if (title.isBlank()) { // Verifica se o título é vazio
            return ResponseEntity.badRequest().body(emptyList())
        }

        val movies = movieService.findMoviesByTitle(title, isChild(jwt.subject)) // Busca os filmes

        return if (movies.isEmpty()) { // Verifica se a lista de filmes está vazia
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        }else {
            ResponseEntity.ok(movies)
        }
    }

    // Search movies by genre
    @GetMapping("/genre/{number}/{offset}")
    fun findByGenre(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(value = "genres") genres: List<String>,
        @PathVariable number : Int,
        @PathVariable offset : Int): ResponseEntity<List<MovieResponseDTO>> {
        if (genres.isEmpty()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val movies = movieService.findMoviesByGenre(genres, isChild(jwt.subject), number, offset)

        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    // Search movies by releaseDate, the format is 'yyyy-MM-dd'
    @GetMapping("/releaseDate/{releaseDate}")
    fun findByReleaseDate(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable releaseDate: String
    ): ResponseEntity<List<MovieResponseDTO>> {
        return try {
            val parsedDate = LocalDate.parse(releaseDate) // Tenta converter a string para LocalDate
            if (parsedDate.isAfter(LocalDate.now())) { // Verifica se a data é no futuro
                ResponseEntity.badRequest().body(emptyList()) // Retorna erro 400 se a data estiver no futuro
            } else {
                val series = movieService.findMoviesByReleaseYear(parsedDate, isChild(jwt.subject)) // Busca as séries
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

    @GetMapping("/recentMovies/{number}")
    fun findRecentMovies(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable number: Int
    ): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findRecentMovies(number, isChild(jwt.subject))
        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    @GetMapping("/topMovies/{number}")
    fun findTopMoviesByScore(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable number: Int
    ): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findTopMoviesByScore(number, isChild(jwt.subject))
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

    // Search movies by id, the expected format is a hexadecimal string composed by 24 characters
    // Expected format for id is a hexadecimal string of 24 characters Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/modelId/{id}")
    fun findByModelId(@PathVariable id: Long): ResponseEntity<MovieResponseDTO> {
        return try {
            val movie = movieService.findMovieByModelId(id)
            if (movie != null) {
                ResponseEntity.ok(movie)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // If movie not found, return 404
            }
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build() // If id isn't valid, return 400
        }
    }

    @PostMapping("/modelIds")
    fun findMultipleByModelId(@RequestBody modelIds: List<Long>): ResponseEntity<List<MovieResponseDTO>> {
        if (modelIds.isEmpty()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val movies = movieService.findMoviesByModelId(modelIds)

        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    // Search all movies, filtering if is child profile
    @GetMapping
    fun findAll(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findAllMovies(isChild(jwt.subject))
        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    // ADMIN ONLY
    // Search all movies
    @GetMapping("/get_all")
    fun findAllMovies(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findAllMovies()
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

    // Auxiliary method to get isChildProfile
    private fun isChild(email: String): Boolean {
        return userService.isChildProfileLogged(email)
    }
}