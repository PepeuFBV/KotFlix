package softwareengineers.kotflix.controller

// importes
//---------------------------------------------------------------------------------------------------------

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.MovieResponseDTO
import softwareengineers.kotflix.service.MovieService
import java.time.LocalDate
import java.time.format.DateTimeParseException

//---------------------------------------------------------------------------------------------------------

@RestController
@RequestMapping("/api/movies")
class MovieController @Autowired constructor(
    private val movieService: MovieService
) {
    // Nessa classe você não encontrará tratamento de exceções com try_cath porque a classe GlobalExceptionHandler trata todas as possíveis
    // exceções que podem ser lançadas nesse controller (IllegalArgumentException)

    // Buscar filmes por título com funções regex (expressões regulares)
    @GetMapping("/title/{title}")
    fun findByTitle(@PathVariable title: String): ResponseEntity<List<MovieResponseDTO>> {
        if (title.isBlank()) { // Verifica se o título é vazio
            return ResponseEntity.badRequest().body(emptyList())
        }
        val movies = movieService.findMoviesByTitle(title) // Busca os filmes

        return if (movies.isEmpty()) { // Verifica se a lista de filmes está vazia
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        }else {
            ResponseEntity.ok(movies)
        }
    }

    // O formato esperado para releaseDate é "yyyy-MM-dd"
    @GetMapping("/releaseDate/{releaseDate}")
    fun findByReleaseDate(@PathVariable releaseDate: String): ResponseEntity<List<MovieResponseDTO>> {
        return try {
            val parsedDate = LocalDate.parse(releaseDate) // Tenta converter a string para LocalDate
            if (parsedDate.isAfter(LocalDate.now())) { // Verifica se a data é no futuro
                ResponseEntity.badRequest().body(emptyList()) // Retorna erro 400 se a data estiver no futuro
            } else {
                val series = movieService.findMoviesByReleaseDate(parsedDate) // Busca as séries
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

    @GetMapping("/genre")
    fun findByGenre(@RequestParam(value = "genres") genres: List<String>): ResponseEntity<List<MovieResponseDTO>> {
        if (genres.isEmpty()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val movies = movieService.findMoviesByGenre(genres)

        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    @GetMapping
    fun findAll(): ResponseEntity<List<MovieResponseDTO>> {
        val movies = movieService.findAllMovies()
        return if (movies.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(movies)
        }
    }

    // formato esperado para id é uma string hexadecimal de 24 caracteres Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/{id}")
    fun findById(@PathVariable id: String): ResponseEntity<MovieResponseDTO> {
        return try {
            val objectId = ObjectId(id)
            val movie = movieService.findMovieById(objectId)
            if (movie != null) {
                ResponseEntity.ok(movie)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se o filme não for encontrado
            }
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build() // Retorna erro 400 se o ID não for válido
        }
    }
}