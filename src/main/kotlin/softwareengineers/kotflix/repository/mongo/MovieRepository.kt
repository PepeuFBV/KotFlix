package softwareengineers.kotflix.repository.mongo

// importes
//---------------------------------------------------------------------------------------------------------

import org.bson.types.ObjectId
import softwareengineers.kotflix.model.entity.mongo.Movie
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

//---------------------------------------------------------------------------------------------------------

@Repository
interface MovieRepository : MongoRepository<Movie, ObjectId> {

    // método para buscar filmes pelo título
    @Query("{ 'title': { \$regex: ?0, \$options: 'i' } }")
    fun findByTitleContains(title: String): List<Movie>

    // métodos para buscar filmes por data de lançamento (caso precise)
    fun findByReleaseDate(releaseDate: LocalDate): List<Movie>

    @Query("{ 'genre': { \$in: ?0 } }") // Query para buscar filmes por gênero
    fun findByGenre(genres: List<Genre>): List<Movie>

    //---------------------------------------------------------------------------------------------------------

    // Explicação da @Query FindByGenre:
    // { 'genre': { \$in: ?0 } }
    // genre: é o campo que queremos buscar
    // \$in: é um operador do MongoDB que verifica se o campo está contido em uma lista
    // ?0: é o primeiro parâmetro passado para o método findByGenre
    // O método findByGenre recebe uma lista de gêneros e retorna uma lista de filmes que contêm pelo menos um dos gêneros da lista

    // Explicação da @Query FindByTitleContains:
    // { 'title': { \$regex: ?0, \$options: 'i' } }
    // title: é o campo que queremos buscar
    // \$regex: é um operador do MongoDB que permite fazer buscas por expressões regulares
    // ?0: é o primeiro parâmetro passado para o método findByTitleContains
    // \$options: 'i' é uma opção que faz a busca ser case-insensitive, ou seja, não diferencia maiúsculas de minúsculas
    // O método findByTitleContains recebe uma string e retorna uma lista de filmes que contêm a string no título

    // Exemplo de uso dos métodos para os endpoints:

    // GET /series/searchByGenre?genres=Action,Drama

    // GET /series/searchByTitle?title=nar
}