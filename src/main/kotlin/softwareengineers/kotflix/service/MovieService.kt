package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.entity.mongo.Movie
import softwareengineers.kotflix.repository.mongo.MovieRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate
import org.bson.types.ObjectId
import softwareengineers.kotflix.model.dto.MovieResponseDTO
import softwareengineers.kotflix.model.dto.UserDTO
import java.time.format.DateTimeFormatter

@Service
class MovieService @Autowired constructor(
    private val repository: MovieRepository,
    private val userService: UserService
) {
    // Uma opção para refatorar esse código seria criar um campo privado para armazenar o valor de "Genre.CHILDREN"
    // Toda vida que algum método dessa classe fosse chamado, seria injetado pelo spring o valor do campo isChildProfile
    // Da conta logada, então, não precisaria repetir o código em todos os métodos, mas a única vantagem seria essa mesma
    // Já que o método para verificar o perfil logado continuariaa sendo chamado toda vida que entrasse aqui.

    fun findMoviesByTitle(title: String, token: UserDTO.RequestToken): List<MovieResponseDTO> {
        require(title.isNotBlank()) { "O título do filme não pode estar em branco." }

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByTitleContainsForChildren(title)
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findByTitleContains(title)
        return movies.map { toMovieResponseDTO(it) }
    }

    fun findMoviesByGenre(genreStrings: List<String>, token: UserDTO.RequestToken): List<MovieResponseDTO> {
        require(genreStrings.isNotEmpty()) { "Forneça pelo menos um gênero." }

        // Converts the list of strings to a list of enums using Enum.entries
        val genres = genreStrings.mapNotNull { genreString ->
            Genre.entries.find { it.name == genreString }
        }

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByGenreAndChildren(genres)
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findByGenre(genres)

        return movies.map { toMovieResponseDTO(it) }
    }

    fun findMoviesByReleaseYear(releaseDate: LocalDate, token: UserDTO.RequestToken): List<MovieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByReleaseYearAndChildren(releaseDate.year)
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findByReleaseYear(releaseDate.year)
        return movies.map { toMovieResponseDTO(it) }
    }

    // Metodo para buscar os filmes mais recentes, tipo, os filmes que foram lancados recentemente
    // Método deve usar a data de lançamento para buscar os filmes mais recentes
    // E buscar os filmes, por exemplo, dos últimos 5 anos
    fun findRecentMovies(token: UserDTO.RequestToken): List<MovieResponseDTO> {
        val twoYearsAgo = LocalDate.now().minusYears(5)

        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByReleaseYearRangeAndChildrenGenre(twoYearsAgo.year, LocalDate.now().year)
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findByReleaseYearRange(twoYearsAgo.year, LocalDate.now().year)
        return movies.map { toMovieResponseDTO(it) }
    }

    fun findMovieById(id: ObjectId): MovieResponseDTO? {
        return repository.findById(id) // Returns an Optional<Movie>
            .map { toMovieResponseDTO(it) }
            .orElse(null)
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

    fun findAllMovies(token: UserDTO.RequestToken): List<MovieResponseDTO> {
        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findByChildrenGenre()
            return movies.map { toMovieResponseDTO(it) }
        }

        val movies = repository.findAll()
        return movies.map { toMovieResponseDTO(it) }
    }

    // Método que retorna os 20 filmes com os maiores scores
    fun findTop20MoviesByScore(number : Int,token: UserDTO.RequestToken): List<MovieResponseDTO> {
        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        var topMovies = repository.findTop20MoviesByScore()

        if (isChildren) {
            topMovies = topMovies.filter { movie -> movie.genre.contains(Genre.CHILDREN) }
        }

        val movies = if (topMovies.size < number) {
            topMovies
        } else {
            topMovies.take(number) // Retorna os 20 filmes com os maiores scores
        }

        return movies.map { toMovieResponseDTO(it) }
    }

    // Método que retorna um filme aleatório
    fun getRandomMovie(token: UserDTO.RequestToken): MovieResponseDTO? {
        // Verifies if the logged user is a child profile
        val isChildren = userService.isChildProfileLogged(token)

        // If the user is a child profile, the search will be filtered by the 'children' genre
        if (isChildren) {
            val movies = repository.findRandomChildrenMovie()
            return  movies?.let { toMovieResponseDTO(it) }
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
        require(movie.director.isNotEmpty()) { "O filme deve ter pelo menos um diretor." }
        require(movie.actors.isNotEmpty()) { "O filme deve ter pelo menos um ator." }
        require(movie.posterUrl.isNullOrBlank()) { "A URL do pôster do filme não pode estar em branco." }
        requireNotNull(movie.videoUrl ?: "") { "A URL do vídeo do filme não pode ser nula." }
        requireNotNull(movie.imageUrl ?: "") { "A URL da imagem de exibição do filme não pode ser nula." }
    }

    // Dedicated function for converting the entity to a DTO
    fun toMovieResponseDTO(movie: Movie): MovieResponseDTO {
        return MovieResponseDTO(
            id = movie.id?.toHexString() ?: "",                 // Converts ObjectId to String
            title = movie.title,
            description = movie.description,
            genre = movie.genre.map { it.name },                // Converts the list of enums to a list of strings
            releaseDate = movie.releaseDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            duration = movie.duration,
            rating = movie.rating,
            score = movie.score,
            director = movie.director,
            actors = movie.actors,
            posterUrl = movie.posterUrl ?: "",
            videoUrl = movie.videoUrl ?: "",
            imageUrl = movie.imageUrl ?: ""
        )
    }

    // todo: fix this method (no error handling)
    fun saveAllMovies(movies: List<MovieResponseDTO>) {
        movies.forEach { movie ->
            val movieEntity = Movie(
                title = movie.title,
                description = movie.description,
                genre = movie.genre.mapNotNull { genreString ->
                    Genre.entries.find { it.name == genreString }
                },
                releaseDate = LocalDate.parse(movie.releaseDate),
                duration = movie.duration,
                rating = movie.rating,
                score = movie.score,
                director = movie.director,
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