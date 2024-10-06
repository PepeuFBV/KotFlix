package softwareengineers.kotflix.controller

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import softwareengineers.kotflix.model.dto.SeasonResponseDTO
import softwareengineers.kotflix.service.SeasonService

@RestController
@RequestMapping("/api/seasons")
class SeasonController @Autowired constructor(
    private val seasonService: SeasonService
) {

    // Search for seasons by title
    @GetMapping("/title/{title}")
    fun findByTitle(@PathVariable title: String): ResponseEntity<List<SeasonResponseDTO>> {
        if (title.isBlank()) {
            return ResponseEntity.badRequest().body(emptyList())
        }
        val seasons = seasonService.findSeasonByTitle(title) // Search for seasons by title

        return if (seasons.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(seasons)
        }
    }

    // Search for seasons by number
    @GetMapping("/{serieId}/number/{number}")
    fun findByNumber(
        @PathVariable serieId: String,
        @PathVariable number: Int
    ): ResponseEntity<SeasonResponseDTO> {
        if (number <= 0) {
            return ResponseEntity.badRequest().body(null)
        }

        val objectId = try {
            ObjectId(serieId)
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().body(null)
        }

        val season = seasonService.findSeasonByNumber(objectId, number)
        return season?.let {
            ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    // Search for seasons by serieId
    @GetMapping("/serie/{serieId}")
    fun findAll(@PathVariable serieId: String): ResponseEntity<List<SeasonResponseDTO>> {
        val objectId = try {
            ObjectId(serieId)
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        return try {
            val seasons = seasonService.findAllSeasons(objectId)
            ResponseEntity.ok(seasons)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        }
    }

    // Search for seasons by ID
    // Expected format for id is a 24-character hexadecimal string Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/{id}") // Busca temporadas por ID da série
    fun findById(@PathVariable id: String): ResponseEntity<SeasonResponseDTO> {
        return try {
            val seasonId = ObjectId(id)
            val season = seasonService.findSeasonById(seasonId) // Search for seasons by ID
            if (season != null) {
                ResponseEntity.ok(season)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // If season isn't found, return 404
            }
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build() // If id isn't valid, return 400
        }
    }
}