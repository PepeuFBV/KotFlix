package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.entity.mongo.Movie
import softwareengineers.kotflix.repository.mongo.MovieRepository
import java.time.LocalDate
import org.bson.types.ObjectId
import org.springframework.data.domain.PageRequest
import softwareengineers.kotflix.model.dto.MovieResponseDTO
import java.time.format.DateTimeFormatter

@Service
class MovieService @Autowired constructor(
    private val repository: MovieRepository,
    private val userService: UserService
) {
    // Uma opção para refatorar esse código seria criar um campo privado para armazenar o valor de "Genre.CHILDREN"
    // Toda vida que algum metodo dessa classe fosse chamado, seria injetado pelo spring o valor do campo isChildProfile
    // Da conta logada, então, não precisaria repetir o código em todos os métodos, mas a única vantagem seria essa mesma
    // Já que o metodo para verificar o perfil logado continuariaa sendo chamado toda vida que entrasse aqui.

    fun findMoviesByTitle(title: String, isChildren: Boolean): List<MovieResponseDTO> {
        require(title.isNotBlank()) { "O título do filme não pode estar em branco." }

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByTitleContainsAndRatingFalse(title)
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findByTitleContainsAndRatingFalse(title)
        return movies.map { toMovieResponseDTO(it) }
    }

    fun findMoviesByGenre(genreStrings: List<String>, isChildren: Boolean, number : Int, offset : Int): List<MovieResponseDTO> {
        require(genreStrings.isNotEmpty()) { "Forneça pelo menos um gênero." }

        if (number <= 0) {
            throw IllegalArgumentException("O número deve ser maior que zero.")
        }

        val pageable = PageRequest.of(offset, number)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        val movies = if (isChildren) {
            repository.findByGenreAndChildren(genreStrings, pageable)
        } else {
            repository.findByGenre(genreStrings, pageable)
        }

        return movies.map { toMovieResponseDTO(it) }
    }

    fun findMoviesByReleaseYear(releaseDate: LocalDate, isChildren: Boolean): List<MovieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByReleaseYearAndChildren(releaseDate.year)
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findByReleaseYear(releaseDate.year)
        return movies.map { toMovieResponseDTO(it) }
    }

    // E buscar os filmes, por exemplo, dos últimos 10 anos
    fun findRecentMovies(numberOfMovie: Int, isChildren: Boolean): List<MovieResponseDTO> {
        // Get all movies
        val allMovies = repository.findAll()

        // Filter and sort movies by release date
        val moviesSorted = allMovies.sortedByDescending { it.releaseDate }

        // If the user is a child profile, filter by 'children' genre and ensure at least 20 movies
        val filteredMovies = if (isChildren) { // todo: check if it's working
            val childrenMovies = moviesSorted.filter { it.rating.equals("False") }
            if (childrenMovies.size >= numberOfMovie) {
                childrenMovies.take(numberOfMovie)
            } else {
                val additionalMovies = moviesSorted.filterNot { it.rating.equals("False") }
                childrenMovies + additionalMovies.take(numberOfMovie - childrenMovies.size)
            }
        } else {
            moviesSorted.take(numberOfMovie)
        }

        return filteredMovies.map { toMovieResponseDTO(it) }
    }

    fun findMovieById(id: ObjectId): MovieResponseDTO? {
        return repository.findById(id) // Returns an Optional<Movie>
            .map { toMovieResponseDTO(it) }
            .orElse(null)
    }

    fun findMovieByModelId(id: Long): MovieResponseDTO? {
        val movie = repository.findByModelId(id) ?: throw NoSuchElementException("Movie with id = ${id} not found")
        return toMovieResponseDTO(movie) // Returns an Optional<Movie>
    }

    fun findMoviesByModelId(modelIds: List<Long>): List<MovieResponseDTO> {
        if (modelIds.isEmpty()) {
            throw IllegalArgumentException("A lista de IDs de modelo não pode estar vazia.")
        }

        val movies = modelIds.map { id ->
            if (id <= 0) {
                throw IllegalArgumentException("O ID do modelo deve ser maior que zero.")
            }
            repository.findByModelId(id) ?: throw NoSuchElementException("Filme com ID de modelo $id não encontrado.")
        }

        return movies.map { toMovieResponseDTO(it) }
    }

    fun findMoviesByActors(actor: String, isChildren: Boolean): List<MovieResponseDTO> {
        require(actor.isNotBlank()) { "O nome do ator não pode estar em branco." }

        val actors = listOf(actor)
        val movies = repository.findByActors(actors)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            return movies.filter { it.genre.contains("Children") }.map { toMovieResponseDTO(it) }
        }

        return movies.map { toMovieResponseDTO(it) }
    }

    fun findMoviesByDirectors(director: String, isChildren: Boolean): List<MovieResponseDTO> {
        require(director.isNotBlank()) { "O nome do diretor não pode estar em branco." }

        print("director: " + director)

        val directorList = listOf(director)
        val movies = repository.findByDirectors(directorList)

        // If the user is a child profile, the search will be filtered by the rating flag 'False'
        if (isChildren) {
            return movies.filter { it.rating.equals("False") }.map { toMovieResponseDTO(it) }
        }

        return movies.map { toMovieResponseDTO(it) }
    }

    fun saveMovie(movie: Movie): MovieResponseDTO { // user won't be able to save movies
        require(movie.id == null) { "O ID do filme não pode ser pré-definido." }

        validateMovie(movie)
        val savedMovie = repository.save(movie)
        return toMovieResponseDTO(savedMovie)
    }

    fun deleteMovieById(id: ObjectId) { // user won't be able to delete movies
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Filme com ID $id não encontrado.")
        }
        repository.deleteById(id)
    }

    fun updateMovie(id: ObjectId, updatedMovie: Movie): MovieResponseDTO? {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Filme com ID $id não encontrado.")
        }
        validateMovie(updatedMovie) // Validates the updated movie
        val movieWithId = updatedMovie.copy(id = id)
        val savedMovie = repository.save(movieWithId)
        return toMovieResponseDTO(savedMovie)
    }

    fun findAllMovies(isChildren: Boolean): List<MovieResponseDTO> {
        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByChildrenGenre()
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findAll()
        return movies.map { toMovieResponseDTO(it) }
    }

    fun findAllMovies(): List<MovieResponseDTO> {
        val movies = repository.findAll()
        return movies.map { toMovieResponseDTO(it) }
    }

    // fun que retorna os filmes com os maiores scores
    fun findTopMoviesByScore(number : Int, isChildren: Boolean): List<MovieResponseDTO> {
        // Validações
        if (number <= 0) {
            throw IllegalArgumentException("O número deve ser maior que zero.")
        }

        // Cria um objeto Pageable com o número de séries a buscar (limitado pelo 'number')
        val pageable = PageRequest.of(0, number)

        var topMovies = repository.findTopMoviesByScore(pageable)

        if (isChildren) {
            topMovies = topMovies.filter { movie -> movie.genre.contains("Children") }
        }

        return topMovies.map { toMovieResponseDTO(it) }
    }

    // Metodo que retorna um filme aleatório
    fun getRandomMovie(email: String): MovieResponseDTO? {
        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(email)

        // If the user is a child profile, the search will be filtee 'children' genrered by th
        if (isChildren) {
            val movies = repository.findRandomChildrenMovie()
            return movies?.let { toMovieResponseDTO(it) }
        }

        val randomMovie = repository.findRandomMovie()
        return randomMovie?.let { toMovieResponseDTO(it) }
    }

    private fun validateMovie(movie: Movie) {
        require(movie.title.isNotBlank()) { "O título do filme não pode estar em branco." }
        require(movie.description.isNotBlank()) { "A descrição do filme não pode estar em branco." }
        require(movie.genre.isNotEmpty()) { "O filme deve ter pelo menos um gênero." }
        require(movie.releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }
        require(movie.duration > 0) { "A duração do filme deve ser maior que zero." }
        require(movie.directors.isNotEmpty()) { "O filme deve ter pelo menos um diretor." }
        require(movie.actors.isNotEmpty()) { "O filme deve ter pelo menos um ator." }
        require(movie.posterUrl.isNullOrBlank()) { "A URL do pôster do filme não pode estar em branco." }
        requireNotNull(movie.videoUrl ?: "") { "A URL do vídeo do filme não pode ser nula." }
        requireNotNull(movie.imageUrl ?: "") { "A URL da imagem de exibição do filme não pode ser nula." }
    }

    // Dedicated function for converting the entity to a DTO
    fun toMovieResponseDTO(movie: Movie): MovieResponseDTO {
        val response = MovieResponseDTO(
            id = movie.id?.toHexString() ?: "",                 // Converts ObjectId to String
            modelId = movie.modelId,
            alternativeTitle = movie.alternativeTitle ?: "",
            language = movie.language ?: "",
            title = movie.title,
            description = movie.description,
            genre = movie.genre,                // Converts the list of enums to a list of strings
            releaseDate = movie.releaseDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            duration = movie.duration,
            rating = movie.rating,
            score = movie.score,
            directors = movie.directors,
            actors = movie.actors,
            posterUrl = movie.posterUrl ?: "",
            videoUrl = movie.videoUrl ?: "",
            imageUrl = movie.imageUrl ?: ""
        )

        return response
    }

    fun saveAllMovies(movies: List<MovieResponseDTO>) {
        movies.forEach { movie ->
            val movieEntity = Movie(
                modelId = movie.modelId,
                title = movie.title,
                alternativeTitle = movie.alternativeTitle,
                language = movie.language,
                description = movie.description?: "",
                genre = movie.genre,
                releaseDate = LocalDate.parse(movie.releaseDate),
                duration = movie.duration,
                rating = movie.rating,
                score = movie.score,
                directors = movie.directors,
                actors = movie.actors,
                posterUrl = movie.posterUrl,
                videoUrl = movie.videoUrl,
                imageUrl = movie.imageUrl
            )
            repository.save(movieEntity)
        }
    }

    // todo: remove debug method
    fun deleteAllMovies() {
        repository.deleteAll()
    }
}