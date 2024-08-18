package softwareengineers.kotflix.service

// importes
//---------------------------------------------------------------------------------------------------------
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.entity.mongo.Movie
import softwareengineers.kotflix.repository.mongo.MovieRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate
import org.bson.types.ObjectId
import softwareengineers.kotflix.model.dto.MovieResponseDTO

//---------------------------------------------------------------------------------------------------------

@Service
class MovieService @Autowired constructor(
    private val repository: MovieRepository
) {
    fun findMoviesByTitle(title: String): List<MovieResponseDTO> {
        require(title.isNotBlank()) { "O título do filme não pode estar em branco." }
        val movies = repository.findByTitle(title)
        return movies.map { toMovieResponseDTO(it) } // Retorno uma lista de MovieResponseDTO
        // Método .map aplica uma função a todos os elementos da coleção criando uma nova coleção transformada
    }

    //---------------------------------------------------------------------------------------------------------

    fun findMoviesByGenre(genre: Genre): List<MovieResponseDTO> {
        if (!Genre.values().contains(genre)) {
            throw IllegalArgumentException("Gênero inválido: $genre")
        }
        val movies = repository.findByGenre(genre)
        return movies.map { toMovieResponseDTO(it) } // Retorno uma lista de MovieResponseDTO
    }

    //---------------------------------------------------------------------------------------------------------

    fun findMoviesByReleaseDate(releaseDate: LocalDate): List<MovieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        val movies = repository.findByReleaseDate(releaseDate)

        return movies.map { toMovieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findMovieById(id: ObjectId): MovieResponseDTO? {
        val movie = repository.findById(id).orElse(null) ?: return null
        return toMovieResponseDTO(movie)
    }

    //---------------------------------------------------------------------------------------------------------

    fun saveMovie(movie: Movie): MovieResponseDTO { // Criei apenas para criar mesmo, mas o usuário não vai salvar filmes
        validateMovie(movie)
        val savedMovie = repository.save(movie)
        return toMovieResponseDTO(savedMovie)
    }

    //---------------------------------------------------------------------------------------------------------

    fun deleteMovieById(id: ObjectId) { // Criei apenas para criar mesmo, mas o usuário não vai deletar filmes
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Filme com ID $id não encontrado.")
        }
        repository.deleteById(id)
    }

    //---------------------------------------------------------------------------------------------------------

    fun updateMovie(id: ObjectId, updatedMovie: Movie): MovieResponseDTO? {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Filme com ID $id não encontrado.")
        }
        validateMovie(updatedMovie)
        val movieWithId = updatedMovie.copy(id = id)
        val savedMovie = repository.save(movieWithId)
        return toMovieResponseDTO(savedMovie)
    }

    fun findAllMovies(): List<MovieResponseDTO> {
        val movies = repository.findAll()
        return movies.map { toMovieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    private fun validateMovie(movie: Movie) {
        require(movie.title.isNotBlank()) { "O título do filme não pode estar em branco." }
        require(movie.description.isNotBlank()) { "A descrição do filme não pode estar em branco." }
        require(movie.genre.isNotEmpty()) { "O filme deve ter pelo menos um gênero." }
        require(movie.releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }
        require(movie.duration > 0) { "A duração do filme deve ser maior que zero." }
        require(movie.director.isNotEmpty()) { "O filme deve ter pelo menos um diretor." }
        require(movie.actors.isNotEmpty()) { "O filme deve ter pelo menos um ator." }
        require(movie.posterUrl.isNullOrBlank()) { "A URL do pôster do filme não pode estar em branco." }
        require(movie.videoUrl.isNullOrBlank()) { "A URL do vídeo do filme não pode estar em branco." }
        require(movie.imageUrl.isNullOrBlank()) { "A URL da imagem de exibição do filme não pode estar em branco." }
    }

    //---------------------------------------------------------------------------------------------------------

    // Essa abordagem de criar uma função dedicada para converter a entidade em um DTO é uma excelente prática
    // Ela mantém o código mais organizado, reutilizável e facilita a manutenção ao separar claramente a lógica de conversão da lógica de negócio.
    fun toMovieResponseDTO(movie: Movie): MovieResponseDTO {
        // Converte List<Genre> para List<String> usando .name para pegar o nome do enum
        val genresAsString = movie.genre.map { it.name }

        // Formata a data (LocalDate ou LocalDateTime) para String no formato desejado
        val releaseYear = movie.releaseDate.year.toString() // estou pegando apenas o ANO!

        return MovieResponseDTO(
            id = movie.id.toString(),           // Converte ObjectId para String
            title = movie.title,
            description = movie.description,
            genre = genresAsString,             // Lista de Strings a partir do enum
            releaseDate = releaseYear,          // Data formatada para String
            duration = movie.duration,
            rating = movie.rating,
            director = movie.director,          // Supondo que seja uma lista de strings
            actors = movie.actors,              // Supondo que seja uma lista de strings
            posterUrl = movie.posterUrl ?: "",  // Substitui null por string vazia
            videoUrl = movie.videoUrl ?: "",    // Substitui null por string vazia
            imageUrl = movie.imageUrl ?: ""     // Substitui null por string vazia
        )
    }

    //---------------------------------------------------------------------------------------------------------
    // filho perdido de judson
}