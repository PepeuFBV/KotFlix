package softwareengineers.kotflix.controller

// importes
//---------------------------------------------------------------------------------------------------------

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import softwareengineers.kotflix.model.dto.EpisodeResponseDTO
import softwareengineers.kotflix.service.EpisodeService

//---------------------------------------------------------------------------------------------------------

@RestController
@RequestMapping("/api/episode")
class EpisodeController @Autowired constructor(
    private val episodeService: EpisodeService
){

    @GetMapping("/title/{title}")
    fun findByTitle(@PathVariable title: String) : ResponseEntity<List<EpisodeResponseDTO>> {
        if (title.isBlank()) {
            return ResponseEntity.badRequest().body(emptyList())
        }
        val episodes = episodeService.findEpisodesByTitle(title)

        return if (episodes.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(episodes)
        }
    }

    @GetMapping("/{seasonId}/number/{number}")
    fun findByNumber(
        @PathVariable seasonId: String,
        @PathVariable number: Int
    ) : ResponseEntity<EpisodeResponseDTO> {
        if (number <= 0) {
            return ResponseEntity.badRequest().body(null)
        }

        val objectId = try {
            ObjectId(seasonId)
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().body(null)
        }

        val episode = episodeService.findEpisodesByNumber(objectId, number)
        return episode?.let {
            ResponseEntity.ok(it)
        } ?: ResponseEntity.notFound().build()
    }

    @GetMapping("/season/{seasonId}")
    fun findAll(@PathVariable seasonId: String) : ResponseEntity<List<EpisodeResponseDTO>> {
        val objectId = try {
            ObjectId(seasonId)
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        return try {
            val episodes = episodeService.findAllEpisodes(objectId) // Busca todos os episódios de uma temporada
            ResponseEntity.ok(episodes)
        } catch (e: IllegalArgumentException) { // Se não encontrar episódios
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        }
    }

    // formato esperado para id é uma string hexadecimal de 24 caracteres Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/{id}") // Busca um episódio pelo ID
    fun findById(@PathVariable id: String) : ResponseEntity<EpisodeResponseDTO> {
        return try {
            val episodeId = ObjectId(id)
            val episode = episodeService.findEpisodeById(episodeId)
            if (episode != null) {
                ResponseEntity.ok(episode)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null)
            }
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null)
        }
    }
}