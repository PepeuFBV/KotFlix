package softwareengineers.kotflix.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.SerieResponseDTO
import softwareengineers.kotflix.service.SerieService
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import softwareengineers.kotflix.model.dto.UserDTO
import java.time.LocalDate
import java.time.format.DateTimeParseException

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/api/series")
class SerieController @Autowired constructor(
    private val serieService: SerieService
) {

    // Searches for series using regex to match the title
    @GetMapping("/title/{title}/{token}")
    fun findByTitle(@PathVariable title: String,
                    @PathVariable token: UserDTO.RequestToken): ResponseEntity<List<SerieResponseDTO>> {
        if (title.isBlank()) {
            return ResponseEntity.badRequest().body(emptyList())
        }
        val series = serieService.findSeriesByTitle(title, token)

        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Search for series by release date
    // Expected format for releaseDate: api/series/releaseDate/2024-08-21
    @GetMapping("/releaseDate/{releaseDate}/{token}")
    fun findByReleaseDate(@PathVariable releaseDate: String,
                          @PathVariable token: UserDTO.RequestToken): ResponseEntity<List<SerieResponseDTO>> {
        return try {
            val parsedDate = LocalDate.parse(releaseDate) // Converts the string to a LocalDate
            if (parsedDate.isAfter(LocalDate.now())) { // Checks if the date is in the future
                ResponseEntity.badRequest().body(emptyList()) // Returns 400 if the date is in the future
            } else {
                val series = serieService.findSeriesByReleaseYear(parsedDate, token)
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
    @GetMapping("/genre/{token}")
    fun findByGenre(@RequestParam(value = "genres") genres: List<String>,
                    @PathVariable token: UserDTO.RequestToken): ResponseEntity<List<SerieResponseDTO>> {
        if (genres.isEmpty()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val series = serieService.findSeriesByGenre(genres, token)

        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Search for all series
    @GetMapping("/{token}")
    fun findAll(@PathVariable token: UserDTO.RequestToken): ResponseEntity<List<SerieResponseDTO>?> {
        val series = serieService.findAllSeries(token)
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Métodos que busca series mais recentes (intervalo está configurado para 5 anos)
    @GetMapping("/recentSeries/{token}")
    fun findSeriesByReleaseYearRange(@PathVariable token: UserDTO.RequestToken): ResponseEntity<List<SerieResponseDTO>> {
        val series = serieService.findSeriesByReleaseYearRange(token)
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Método que busca as séries mais bem avaliadas
    @GetMapping("/topSeries/{number}/{token}")
    fun findTopRatedSeries(@PathVariable number: Int,
                           @PathVariable token: UserDTO.RequestToken): ResponseEntity<List<SerieResponseDTO>> {
        val series = serieService.findTop20SeriesByScore(number, token)
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // If the series is not found, return 404
        } else {
            ResponseEntity.ok(series)
        }
    }

    // Método que busca uma série aleatória
    @GetMapping("/random/{token}")
    fun findRandomSerie(@PathVariable token: UserDTO.RequestToken): ResponseEntity<SerieResponseDTO> {
        val serie = serieService.findRandomSerie(token)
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
}