package softwareengineers.kotflix.controller

// Código de qualidatxch

// importes
//---------------------------------------------------------------------------------------------------------

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.SerieResponseDTO
import softwareengineers.kotflix.service.SerieService
import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import java.time.LocalDate
import java.time.format.DateTimeParseException

//---------------------------------------------------------------------------------------------------------

@RestController
@RequestMapping("/api/series")
class SerieController @Autowired constructor(
    private val serieService: SerieService
) {

    // Busca séries por título com funções regex (expressões regulares)
    @GetMapping("/title/{title}")
    fun findByTitle(@PathVariable title: String): ResponseEntity<List<SerieResponseDTO>> {
        if (title.isBlank()) { // Verifica se o título é vazio
            return ResponseEntity.badRequest().body(emptyList())
        }
        val series = serieService.findSeriesByTitle(title) // Busca as séries

        return if (series.isEmpty()) { // Verifica se a lista de séries está vazia
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(series)
        }
    }

    // O formato esperado para releaseDate: http://localhost:8080/api/series/releaseDate/2024-08-21
    @GetMapping("/releaseDate/{releaseDate}")
    fun findByReleaseDate(@PathVariable releaseDate: String): ResponseEntity<List<SerieResponseDTO>> {
        return try {
            val parsedDate = LocalDate.parse(releaseDate) // Tenta converter a string para LocalDate
            if (parsedDate.isAfter(LocalDate.now())) { // Verifica se a data é no futuro
                ResponseEntity.badRequest().body(emptyList()) // Retorna erro 400 se a data estiver no futuro
            } else {
                val series = serieService.findSeriesByReleaseDate(parsedDate) // Busca as séries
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
    fun findByGenre(@RequestParam(value = "genres") genres: List<String>): ResponseEntity<List<SerieResponseDTO>> {
        if (genres.isEmpty()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val series = serieService.findSeriesByGenre(genres)

        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // Retorna erro 404 se a série não for encontrada
        } else {
            ResponseEntity.ok(series)
        }
    }

    @GetMapping
    fun findAll(): ResponseEntity<List<SerieResponseDTO>?> {
        val series = serieService.findAllSeries()
        return if (series.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // Retorna erro 404 se a série não for encontrada
        } else {
            ResponseEntity.ok(series)
        }
    }

    // formato esperado para id é uma string hexadecimal de 24 caracteres Ex: {60c72b2f9b1e8b5f3c1f3c9f}
    @GetMapping("/{id}")
    fun findById(@PathVariable id: String): ResponseEntity<SerieResponseDTO> {
        return try { // Try to convert the id to an ObjectId
            val objectId = ObjectId(id) // Tenta converter a string para ObjectId (pode gerar IllegalArgumentException)
            val serie = serieService.findSerieById(objectId)
            if (serie != null) {
                ResponseEntity.ok(serie)
            } else {
                ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se a série não for encontrada
            }
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se o ID não for válido
        }
    }
}