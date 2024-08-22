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
        val movies = repository.findByTitleContains(title)
        return movies.map { toMovieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findMoviesByGenre(genreStrings: List<String>): List<MovieResponseDTO> {
        require(genreStrings.isNotEmpty()) { "Forneça pelo menos um gênero." }

        // Converta a lista de strings para uma lista de enums usando Enum.entries
        val genres = genreStrings.mapNotNull { genreString ->
            Genre.entries.find { it.name == genreString }
        }

        // Encontre filmes pelo gênero
        val movies = repository.findByGenre(genres)

        // Converta a lista de filmes para uma lista de MovieResponseDTO
        return movies.map { toMovieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findMoviesByReleaseDate(releaseDate: LocalDate): List<MovieResponseDTO> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }

        val movies = repository.findByReleaseDate(releaseDate)

        return movies.map { toMovieResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findMovieById(id: ObjectId): MovieResponseDTO? {
        return repository.findById(id) // findById retorna um Optional<Movie>
            .map { toMovieResponseDTO(it) } // Se o Optional não for vazio, mapeia o objeto para um MovieResponseDTO
            .orElse(null) // Se o Optional for vazio, retorna null
    }

    //---------------------------------------------------------------------------------------------------------

    fun saveMovie(movie: Movie): MovieResponseDTO { // Criei apenas para criar mesmo, mas o usuário não vai salvar filmes
        // Não pode ter o ID pré-definido
        require(movie.id == null) { "O ID do filme não pode ser pré-definido." }

        validateMovie(movie) // Valida o filme antes de salvar
        val savedMovie = repository.save(movie) // Salva o filme no banco de dados
        return toMovieResponseDTO(savedMovie) // Converte o filme salvo para um DTO e retorna
    }

    //---------------------------------------------------------------------------------------------------------

    fun deleteMovieById(id: ObjectId) { // Criei apenas para criar mesmo, mas o usuário não vai deletar filmes
        if (!repository.existsById(id)) { // Verifica se o filme com o ID existe
            throw IllegalArgumentException("Filme com ID $id não encontrado.") // Se não existir, lança uma exceção
        }
        repository.deleteById(id) // Se existir, deleta o filme
    }

    //---------------------------------------------------------------------------------------------------------

    fun updateMovie(id: ObjectId, updatedMovie: Movie): MovieResponseDTO? {
        if (!repository.existsById(id)) { // Verifica se o filme com o ID fornecido existe
            throw IllegalArgumentException("Filme com ID $id não encontrado.") // Se não existir, lança uma exceção
        }
        validateMovie(updatedMovie) // Valida o filme atualizado
        val movieWithId = updatedMovie.copy(id = id) // Copia o filme atualizado e adiciona o ID
        val savedMovie = repository.save(movieWithId) // Salva o filme atualizado
        return toMovieResponseDTO(savedMovie)  // Converte o filme salvo para um DTO e retorna
    }

    //---------------------------------------------------------------------------------------------------------

    fun findAllMovies(): List<MovieResponseDTO> {
        val movies = repository.findAll() // Busca todos os filmes
        return movies.map { toMovieResponseDTO(it) } // Converte a lista de filmes para uma lista de MovieResponseDTO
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
        requireNotNull(movie.videoUrl ?: "") { "A URL do vídeo do filme não pode ser nula." }
        requireNotNull(movie.imageUrl ?: "") { "A URL da imagem de exibição do filme não pode ser nula." }
    }

    //---------------------------------------------------------------------------------------------------------

    // Essa abordagem de criar uma função dedicada para converter a entidade em um DTO é uma excelente prática
    // Ela mantém o código mais organizado, reutilizável e facilita a manutenção ao separar claramente a lógica de conversão da lógica de negócio.
    fun toMovieResponseDTO(movie: Movie): MovieResponseDTO {
        return MovieResponseDTO(
            id = movie.id?.toHexString() ?: "",                 // Converte ObjectId para String
            title = movie.title,                                // Título do filme
            description = movie.description,                    // Descrição do filme
            genre = movie.genre.map { it.name },                // Converte lista de Genre para lista de String
            releaseDate = movie.releaseDate.toString(),         // Data formatada para String
            duration = movie.duration,                          // Duração do filme
            rating = movie.rating,                              // Avaliação do filme
            director = movie.director,                          // Supondo que seja uma lista de strings
            actors = movie.actors,                              // Supondo que seja uma lista de strings
            posterUrl = movie.posterUrl ?: "",                  // Substitui null por string vazia
            videoUrl = movie.videoUrl ?: "",                    // Substitui null por string vazia
            imageUrl = movie.imageUrl ?: ""                     // Substitui null por string vazia
        )
    }

    //---------------------------------------------------------------------------------------------------------
    // filho perdido de judson
}