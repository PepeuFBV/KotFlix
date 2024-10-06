package softwareengineers.kotflix.service

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.SerieResponseDTO
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.repository.mongo.SerieRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class SerieService @Autowired constructor(
    private val repository: SerieRepository,
    private val userService: UserService
) {
    fun findSeriesByTitle(title: String, token: UserDTO.RequestToken): List<SerieResponseDTO> {
        require(title.isNotBlank()) { "O título da série não pode estar em branco." }

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByTitleContainsForChildren(title)
            return series.map { toSerieResponseDTO(it) }
        }

        val series = repository.findByTitleContains(title)
        return series.map { toSerieResponseDTO(it) }
    }

    fun findSeriesByReleaseYear(releaseDate: LocalDate, token: UserDTO.RequestToken): List<SerieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByReleaseYearAndChildren(releaseDate.year)
            return series.map { toSerieResponseDTO(it) }
        }

        val series = repository.findByReleaseYear(releaseDate.year)
        return series.map { toSerieResponseDTO(it) }
    }

    fun findAllSeries(token: UserDTO.RequestToken): List<SerieResponseDTO> {
        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByChildrenGenre()
            return series.map { toSerieResponseDTO(it) }
        }

        val serie = repository.findAll()
        return serie.map { toSerieResponseDTO(it) }
    }


    fun findSeriesByGenre(genreStrings: List<String>, token: UserDTO.RequestToken): List<SerieResponseDTO> {
        require(genreStrings.isNotEmpty()) { "Forneça pelo menos um gênero." }

        // Converts a list of genre strings to a list of Genre enums
        val genres = genreStrings.mapNotNull { genreString ->
            Genre.entries.find { it.name == genreString }
        }

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByGenreAndChildren(genres)
            return series.map { toSerieResponseDTO(it) }
        }

        val series = repository.findByGenre(genres)

        return series.map { toSerieResponseDTO(it) }
    }

    // Método que busca seriess eme um intervalo de anos de lançamento
    fun findSeriesByReleaseYearRange(token: UserDTO.RequestToken): List<SerieResponseDTO> {
        val startYear = LocalDate.now().minusYears(5).year

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByReleaseYearRangeAndChildrenGenre(startYear, LocalDate.now().year)
            return series.map { toSerieResponseDTO(it) }
        }

        val series = repository.findByReleaseYearRange(startYear, LocalDate.now().year)
        return series.map { toSerieResponseDTO(it) }
    }

    fun findSerieById(id: ObjectId): SerieResponseDTO? {
        return repository.findById(id) // Returns an Optional<Serie>
            .map { toSerieResponseDTO(it) }
            .orElse(null)
    }

    // Método que retorna as 20 series com os maiores scores
    fun findTop20SeriesByScore(number : Int, token: UserDTO.RequestToken): List<SerieResponseDTO> {
        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        var topSeries = repository.findTop20SerieByScore()

        if (isChildren) {
            topSeries = topSeries.filter { serie -> serie.genre.contains(Genre.CHILDREN) }
        }

        val series = if (topSeries.size < number) {
            topSeries
        } else {
            topSeries.take(number) // Retorna os 20 filmes com os maiores scores
        }

        return series.map { toSerieResponseDTO(it) }
    }

    // Método que retorna uma seriee aleatório
    fun findRandomSerie(token: UserDTO.RequestToken): SerieResponseDTO? {
        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findRandomChildrenSerie()
            return  series?.let { toSerieResponseDTO(it) }
        }

        val randomSerie = repository.findRandomSerie()
        return randomSerie?.let { toSerieResponseDTO(it) }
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
            releaseDate = serie.releaseDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            genre = serie.genre.map { it.name },
            description = serie.description,
            director = serie.director,
            actors = serie.actors,
            videoUrl = serie.videoUrl ?: "",
            imageUrl = serie.imageUrl ?: ""
        )
    }
}