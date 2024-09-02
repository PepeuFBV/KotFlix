package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import softwareengineers.kotflix.model.entity.mongo.Movie
import org.springframework.data.mongodb.repository.MongoRepository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

interface MovieRepository : MongoRepository<Movie, ObjectId> {

    // método para buscar filmes pelo título
    fun findByTitle(title: String): List<Movie>

    // método para buscar filmes por gênero
    fun findByGenre(genre: Genre): List<Movie>

    // métodos para buscar filmes por data de lançamento (caso precise)
    fun findByReleaseDate(releaseDate: LocalDate): List<Movie>

    // Se necessário criar buscar mais complexas, usar annotation @Query
}