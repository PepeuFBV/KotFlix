package softwareengineers.kotflix.service

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.SerieResponseDTO
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.repository.mongo.SerieRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

@Service
class SerieService @Autowired constructor(
    private val repository: SerieRepository
) {

    fun findSeriesByTitle(title: String): List<SerieResponseDTO> {
        require(title.isNotBlank()) { "O título da série não pode estar em branco." }
        val series = repository.findByTitleContains(title)
        return series.map { toSerieResponseDTO(it) }
    }

    fun findSeriesByReleaseDate(releaseDate: LocalDate): List<SerieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        val series = repository.findByReleaseDate(releaseDate)
        return series.map { toSerieResponseDTO(it) }
    }

    fun findAllSeries(): List<SerieResponseDTO> {
        val serie = repository.findAll()
        return serie.map { toSerieResponseDTO(it) }
    }


    fun findSeriesByGenre(genreStrings: List<String>): List<SerieResponseDTO> {
        require(genreStrings.isNotEmpty()) { "Forneça pelo menos um gênero." }

        // Converts a list of genre strings to a list of Genre enums
        val genres = genreStrings.mapNotNull { genreString ->
            Genre.entries.find { it.name == genreString }
        }

        val series = repository.findByGenre(genres)

        return series.map { toSerieResponseDTO(it) }
    }

    fun findSerieById(id: ObjectId): SerieResponseDTO? {
        return repository.findById(id) // Returns an Optional<Serie>
            .map { toSerieResponseDTO(it) }
            .orElse(null)
    }

    fun saveSerie(serie: Serie): SerieResponseDTO {
        require(serie.id == null) { "A série não pode ter um ID pré-definido." }

        validateSerie(serie)
        val savedSerie = repository.save(serie)
        return toSerieResponseDTO(savedSerie)
    }

    fun deleteSerieById(id: ObjectId) {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        repository.deleteById(id)
    }

    fun updateSerie(id: ObjectId, updatedSerie: Serie): SerieResponseDTO? {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        validateSerie(updatedSerie)
        val serieWithId = updatedSerie.copy(id = id)
        val savedSerie = repository.save(serieWithId)
        return toSerieResponseDTO(savedSerie)
    }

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

    fun toSerieResponseDTO(serie: Serie): SerieResponseDTO {
        return SerieResponseDTO(
            id = serie.id?.toHexString() ?: "", // Converts ObjectId to String or uses an empty string if it's null
            seasonIds = serie.seasonIds.map { it.toHexString() }, // Converts a list of ObjectId to a list of String
            title = serie.title,
            releaseDate = serie.releaseDate.year.toString(),
            genre = serie.genre.map { it.name },
            description = serie.description,
            director = serie.director,
            actors = serie.actors,
            videoUrl = serie.videoUrl ?: "",
            imageUrl = serie.imageUrl ?: ""
        )
    }

}