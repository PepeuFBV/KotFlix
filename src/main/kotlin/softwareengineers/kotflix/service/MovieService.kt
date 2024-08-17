package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.entity.mongo.Movie
import softwareengineers.kotflix.repository.mongo.MovieRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate
import org.bson.types.ObjectId

@Service
class MovieService @Autowired constructor(
    private val repository: MovieRepository
) {
    fun findMoviesByTitle(title: String): List<Movie> {
        require(title.isNotBlank()) { "O título do filme não pode estar em branco." }
        return repository.findByTitle(title)
    }

    fun findMoviesByGenre(genre: Genre): List<Movie> {
        if (!Genre.values().contains(genre)) {
            throw IllegalArgumentException("Gênero inválido: $genre")
        }

        return repository.findByGenre(genre)
    }

    fun findMoviesByReleaseDate(releaseDate: LocalDate): List<Movie> {
        require(releaseDate <= LocalDate.now()) { "A data de lançamento não pode ser no futuro." }
        return repository.findByReleaseDate(releaseDate)
    }

    fun findMovieById(id: ObjectId): Movie? {
        return repository.findById(id).orElse(null)
    }

    fun saveMovie(movie: Movie): Movie {
        validateMovie(movie)
        return repository.save(movie)
    }

    fun deleteMovieById(id: ObjectId) {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Filme com ID $id não encontrado.")
        }
        repository.deleteById(id)
    }

    fun updateMovie(id: ObjectId, updatedMovie: Movie): Movie? {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Filme com ID $id não encontrado.")
        }
        validateMovie(updatedMovie)
        return repository.save(updatedMovie.copy(id = id))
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
        require(movie.videoUrl.isNullOrBlank()) { "A URL do vídeo do filme não pode estar em branco." }
        require(movie.imageUrl.isNullOrBlank()) { "A URL da imagem de exibição do filme não pode estar em branco." }
    }
}