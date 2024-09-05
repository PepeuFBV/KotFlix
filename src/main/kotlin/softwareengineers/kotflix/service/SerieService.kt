package softwareengineers.kotflix.service

// importes
//---------------------------------------------------------------------------------------------------------

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.SerieResponseDTO
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.repository.mongo.SerieRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

//---------------------------------------------------------------------------------------------------------

@Service
class SerieService @Autowired constructor(
    private val repository: SerieRepository
) {

    //---------------------------------------------------------------------------------------------------------

    fun findSeriesByTitle(title: String): List<SerieResponseDTO> {
        require(title.isNotBlank()) { "O título da série não pode estar em branco." }
        val series = repository.findByTitleContains(title)
        return series.map { toSerieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findSeriesByReleaseDate(releaseDate: LocalDate): List<SerieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        val series = repository.findByReleaseDate(releaseDate)
        return series.map { toSerieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findAllSeries(): List<SerieResponseDTO> { // Retorna todas as séries (apesar de não ter sentido)
        val serie = repository.findAll()
        return serie.map { toSerieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findSeriesByGenre(genreStrings: List<String>): List<SerieResponseDTO> {
        require(genreStrings.isNotEmpty()) { "Forneça pelo menos um gênero." }

        // Converta a lista de strings para uma lista de enums usando Enum.entries
        val genres = genreStrings.mapNotNull { genreString ->
            Genre.entries.find { it.name == genreString }
        }

        // Encontre séries pelo gênero
        val series = repository.findByGenre(genres)

        // Converta a lista de séries para uma lista de SerieResponseDTO e retorne
        return series.map { toSerieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findSerieById(id: ObjectId): SerieResponseDTO? {
        return repository.findById(id) // findById retorna um Optional<Serie>
            .map { toSerieResponseDTO(it) } // Se o Optional não for vazio, mapeia o objeto para um SerieResponseDTO
            .orElse(null) // Se o Optional for vazio, retorna null
    }

    //---------------------------------------------------------------------------------------------------------

    fun saveSerie(serie: Serie): SerieResponseDTO {
        // não pode ter um ID pré-definido
        require(serie.id == null) { "A série não pode ter um ID pré-definido." }

        validateSerie(serie)
        val savedSerie = repository.save(serie)
        return toSerieResponseDTO(savedSerie)
    }

    //---------------------------------------------------------------------------------------------------------

    fun deleteSerieById(id: ObjectId) {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        repository.deleteById(id)
    }

    //---------------------------------------------------------------------------------------------------------

    fun updateSerie(id: ObjectId, updatedSerie: Serie): SerieResponseDTO? {
        if (!repository.existsById(id)) { // Verifica se a série com o ID fornecido existe
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        validateSerie(updatedSerie) // Valida a série atualizada
        val serieWithId = updatedSerie.copy(id = id)  // Copia a série atualizada e adiciona o ID
        val savedSerie = repository.save(serieWithId) // Salva a série atualizada
        return toSerieResponseDTO(savedSerie) // Converte a série salva para um SerieResponseDTO
    }

    //---------------------------------------------------------------------------------------------------------

    private fun validateSerie(serie: Serie) {
        require(serie.title.isNotBlank()) { "O título da série não pode estar em branco." }
        require(serie.releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }
        require(serie.genre.isNotEmpty()) { "A série precisa ter pelo menos um gênero." }
        require(serie.description.isNotBlank()) { "A série precisa ter uma descrição." }
        require(serie.director.isNotEmpty()) { "A série precisa ter pelo menos um diretor." }
        require(serie.actors.isNotEmpty()) { "A série precisa ter pelo menos um ator." }
        requireNotNull(serie.videoUrl ?: "") { "A URL do vídeo do filme não pode ser nula." }
        requireNotNull(serie.imageUrl ?: "") { "A URL da imagem de exibição do filme não pode ser nula." }
    }

    //---------------------------------------------------------------------------------------------------------

    fun toSerieResponseDTO(serie: Serie): SerieResponseDTO {
        return SerieResponseDTO(
            id = serie.id?.toHexString() ?: "", // Converte ObjectId para String ou usa uma string vazia se for null
            seasonIds = serie.seasonIds.map { it.toHexString() }, // Mapeia ObjectId para String ou usa uma lista vazia se for null
            title = serie.title, // Título da série
            releaseDate = serie.releaseDate.year.toString(), // Ano de lançamento da série
            genre = serie.genre.map { it.name }, // Converte a lista de gêneros para uma lista de strings
            description = serie.description, // Descrição da série
            director = serie.director, // Nome(s) do diretor(es)
            actors = serie.actors, // Nome dos atores principais
            videoUrl = serie.videoUrl ?: "", // URL do vídeo de apresentação da série (opcional)
            imageUrl = serie.imageUrl ?: "" // URL da imagem de capa da série (opcional)
        )
    }
}