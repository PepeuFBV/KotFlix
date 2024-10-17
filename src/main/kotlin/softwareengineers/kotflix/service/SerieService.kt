package softwareengineers.kotflix.service

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.SerieResponseDTO
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.repository.mongo.SerieRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class SerieService @Autowired constructor(
    private val repository: SerieRepository
) {
    fun findSeriesByTitle(title: String, isChildren: Boolean): List<SerieResponseDTO> {
        require(title.isNotBlank()) { "O título da série não pode estar em branco." }

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByTitleContainsForChildren(title)
            return series.map { toSerieResponseDTO(it) }
        }

        val series = repository.findByTitleContains(title)
        return series.map { toSerieResponseDTO(it) }
    }

    fun findSerieByModelId(id: Long): SerieResponseDTO? {
        val serie = repository.findSerieByModelId(id) ?: throw NoSuchElementException("Movie with id = ${id} not found")
        return toSerieResponseDTO(serie)
    }

    fun findSeriesByReleaseYear(releaseDate: LocalDate, isChildren: Boolean): List<SerieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByReleaseYearAndChildren(releaseDate.year)
            return series.map { toSerieResponseDTO(it) }
        }

        val series = repository.findByReleaseYear(releaseDate.year)
        return series.map { toSerieResponseDTO(it) }
    }

    fun findSeriesByActors(actor: String, isChildren: Boolean): List<SerieResponseDTO> {
        require(actor.isNotBlank()) { "O nome do ator não pode estar em branco." }

        val actors = listOf(actor)
        val series = repository.findByActors(actors)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            return series.filter { it.genre.contains(Genre.CHILDREN) }.map { toSerieResponseDTO(it) }
        }

        return series.map { toSerieResponseDTO(it) }
    }

    fun findSeriesByDirectors(director: String, isChildren: Boolean): List<SerieResponseDTO> {
        require(director.isNotBlank()) { "O nome do diretor não pode estar em branco." }

        val directors = listOf(director)
        val series = repository.findByDirectors(directors)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            return series.filter { it.genre.contains(Genre.CHILDREN) }.map { toSerieResponseDTO(it) }
        }

        return series.map { toSerieResponseDTO(it) }
    }

    fun findAllSeries(isChildren: Boolean): List<SerieResponseDTO> {
        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val series = repository.findByChildrenGenre()
            return series.map { toSerieResponseDTO(it) }
        }

        val serie = repository.findAll()
        return serie.map { toSerieResponseDTO(it) }
    }

    fun findAllSeries(): List<SerieResponseDTO> {
        val serie = repository.findAll()
        return serie.map { toSerieResponseDTO(it) }
    }

    fun findSeriesByGenre(genreStrings: List<String>, isChildren: Boolean, number : Int, offset : Int): List<SerieResponseDTO> {
        require(genreStrings.isNotEmpty()) { "Forneça pelo menos um gênero." }

        // Validações
        if (number <= 0) {
            throw IllegalArgumentException("O número deve ser maior que zero.")
        }

        // Cria um objeto Pageable com o número de séries a buscar (limitado pelo 'number')
        val pageable = PageRequest.of(offset, number)

        // Converts a list of genre strings to a list of Genre enums
        val genres = genreStrings.mapNotNull { genreString ->
            Genre.entries.find { it.name == genreString }
        }

        // If the user is a child profile, the search will be filtered by the 'children' genre
        val series = if (isChildren) {
            repository.findByGenreAndChildren(genres, pageable)
        } else {
            repository.findByGenre(genres, pageable)
        }

        return series.map { toSerieResponseDTO(it) }
    }

    // Metodo que busca series eme um intervalo de anos de lançamento
    fun findSeriesByReleaseYearRange(isChildren: Boolean): List<SerieResponseDTO> {
        val startYear = LocalDate.now().minusYears(5).year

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

    fun findTopSeriesByScore(number: Int, isChildren: Boolean): List<SerieResponseDTO> {
        // Validações
        if (number <= 0) {
            throw IllegalArgumentException("O número deve ser maior que zero.")
        }

        // Cria um objeto Pageable com o número de séries a buscar (limitado pelo 'number')
        val pageable = PageRequest.of(0, number)

        // Busca as séries com os maiores scores
        var topSeries = repository.findTopSeriesByScore(pageable)

        // Se o perfil for infantil, filtra apenas as séries do gênero CHILDREN
        if (isChildren) {
            topSeries = topSeries.filter { serie -> serie.genre.contains(Genre.CHILDREN) }
        }

        // Mapeia as séries para o formato SerieResponseDTO
        return topSeries.map { toSerieResponseDTO(it) }
    }

    // Metodo que retorna uma seriee aleatório
    fun findRandomSerie(isChildren: Boolean): SerieResponseDTO? {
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
        require(serie.directors.isNotEmpty()) { "A série precisa ter pelo menos um diretor." }
        require(serie.actors.isNotEmpty()) { "A série precisa ter pelo menos um ator." }
        requireNotNull(serie.videoUrl ?: "") { "A URL do vídeo do filme não pode ser nula." }
        requireNotNull(serie.imageUrl ?: "") { "A URL da imagem de exibição do filme não pode ser nula." }
    }

    fun toSerieResponseDTO(serie: Serie): SerieResponseDTO {
        return SerieResponseDTO(
            id = serie.id?.toHexString() ?: "", // Converts ObjectId to String or uses an empty string if it's null
            modelId = serie.modelId,
            alternativeTitle = serie.alternativeTitle ?: "",
            language = serie.language ?: "",
            seasonIds = serie.seasonIds.map { it.toHexString() }, // Converts a list of ObjectId to a list of String
            title = serie.title,
            releaseDate = serie.releaseDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            genre = serie.genre.map { it.name },
            description = serie.description,
            directors = serie.directors,
            actors = serie.actors,
            videoUrl = serie.videoUrl ?: "",
            imageUrl = serie.imageUrl ?: "",
            score = serie.score,
            rating = serie.rating
        )
    }
}