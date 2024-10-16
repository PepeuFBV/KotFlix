package softwareengineers.kotflix.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.SerieResponseDTO
import softwareengineers.kotflix.service.SerieService
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import softwareengineers.kotflix.model.dto.MovieResponseDTO
import softwareengineers.kotflix.service.UserService
import java.time.LocalDate
import java.time.format.DateTimeParseException

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/series")
class SerieController @Autowired constructor(
    private val serieService: SerieService,
    private val userService: UserService
) {

    // Searches for series using regex to match the title
    @GetMapping("/title/{title}")
    fun findByTitle(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable title: String,
    ): ResponseEntity<List<SerieResponseDTO>> {
        if (title.isBlank()) {
            return ResponseEntity.badRequest().body(emptyList())
        }
        val series = serieService.findSeriesByTitle(title, isChild(jwt.subject))

        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Search for series by release date
    // Expected format for releaseDate: api/series/releaseDate/2024-08-21
    @GetMapping("/releaseDate/{releaseDate}")
    fun findByReleaseDate(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable releaseDate: String,
    ): ResponseEntity<List<SerieResponseDTO>> {
        return try {
            val parsedDate = LocalDate.parse(releaseDate) // Converts the string to a LocalDate
            if (parsedDate.isAfter(LocalDate.now())) { // Checks if the date is in the future
                ResponseEntity.badRequest().body(emptyList()) // Returns 400 if the date is in the future
            } else {
                val series = serieService.findSeriesByReleaseYear(parsedDate, isChild(jwt.subject))
                if (series.isEmpty()) {
                    ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
                } else {
                    ResponseEntity.ok(series)
                }
            }
        } catch (e: DateTimeParseException) { // Parse exception if the date is in an invalid format
            ResponseEntity.badRequest().body(emptyList()) // Returns 400 if the date is in an invalid format
        }
    }

    // Search for series by genre
    @GetMapping("/genre/{number}/{offset}")
    fun findByGenre(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(value = "genres") genres: List<String>,
        @PathVariable number : Int,
        @PathVariable offset : Int): ResponseEntity<List<SerieResponseDTO>> {
        if (genres.isEmpty()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val series = serieService.findSeriesByGenre(genres, isChild(jwt.subject), number, offset)

        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Search series by id, the expected format is a hexadecimal string composed by 24 characters
    // Expected format for id is a hexadecimal string of 24 characters Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/modelId/{id}")
    fun findByModelId(@PathVariable id: Long): ResponseEntity<SerieResponseDTO> {
        return try {
            val serie = serieService.findSerieByModelId(id)
            if (serie != null) {
                ResponseEntity.ok(serie)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // If movie not found, return 404
            }
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build() // If id isn't valid, return 400
        }
    }

    // Search for all series, filtering by the user's profile
    @GetMapping
    fun findAll(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<SerieResponseDTO>?> {
        val series = serieService.findAllSeries(isChild(jwt.subject))
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // ADMIN ONLY
    // Search for all series
    @GetMapping("/all")
    fun findAllAdmin(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<SerieResponseDTO>?> {
        val series = serieService.findAllSeries()
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Métodos que busca series mais recentes (intervalo está configurado para 5 anos)
    @GetMapping("/recentSeries")
    fun findSeriesByReleaseYearRange(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<SerieResponseDTO>> {
        val series = serieService.findSeriesByReleaseYearRange(isChild(jwt.subject))
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Metodo que busca as séries mais bem avaliadas
    @GetMapping("/topSeries/{number}")
    fun findTopSeriesByScore(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable number: Int
    ): ResponseEntity<List<SerieResponseDTO>> {
        val series = serieService.findTopSeriesByScore(number, isChild(jwt.subject))
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Metodo que busca uma série aleatória
    @GetMapping("/random")
    fun findRandomSerie(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<SerieResponseDTO> {
        val serie = serieService.findRandomSerie(isChild(jwt.subject))
        return if (serie != null) {
            ResponseEntity.ok(serie)
        } else {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // If series isn't found, return 404
        }
    }

    // Search for series by id
    // Expected format for id is a 24-character hexadecimal string Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/{id}")
    fun findById(@PathVariable id: String): ResponseEntity<SerieResponseDTO> {
        return try { // Try to convert the string to an ObjectId (can throw IllegalArgumentException)
            val objectId = ObjectId(id)
            val serie = serieService.findSerieById(objectId)
            if (serie != null) {
                ResponseEntity.ok(serie)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // If series isn't found, return 404
            }
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // If the id is invalid, return 400
        }
    }

    // Auxiliary method to get isChildProfile
    private fun isChild(email: String): Boolean {
        return userService.isChildProfileLogged(email)
    }
}