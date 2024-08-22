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
import softwareengineers.kotflix.model.dto.SeasonResponseDTO
import softwareengineers.kotflix.service.SeasonService

//---------------------------------------------------------------------------------------------------------

@RestController
@RequestMapping("/api/seasons")
class SeasonController @Autowired constructor(
    private val seasonService: SeasonService
) {

    @GetMapping("/title/{title}") // Busca temporadas pelo título
    fun findByTitle(@PathVariable title: String): ResponseEntity<List<SeasonResponseDTO>> {
        if (title.isBlank()) { // Verifica se o título é vazio
            return ResponseEntity.badRequest().body(emptyList())
        }
        val seasons = seasonService.findSeasonByTitle(title) // Busca as temporadas

        return if (seasons.isEmpty()) { // Verifica se a lista de temporadas está vazia
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(seasons)
        }
    }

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

    // formato esperado para id é uma string hexadecimal de 24 caracteres Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/{id}") // Busca temporadas por ID da série
    fun findById(@PathVariable id: String): ResponseEntity<SeasonResponseDTO> {
        return try {
            val seasonId = ObjectId(id)
            val season = seasonService.findSeasonById(seasonId) // Busca as temporadas
            if (season != null) { // Verifica se a lista de temporadas está vazia
                ResponseEntity.ok(season) // Retorna a lista de temporadas
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se a temporada não for encontrada
            }
        } catch (e: IllegalArgumentException) {
            return ResponseEntity.badRequest().build() // Retorna erro 400 se o ID não for válido
        }
    }
}