package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.mongo.Movie
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

@Repository
interface SerieRepository : MongoRepository<Serie, ObjectId> {
        // Search series by title
        @Query("{ 'title': { \$regex: ?0, \$options: 'i' } }") // Query to search series by title
        fun findByTitleContains(title: String): List<Serie>

        @Query("{ 'title': { \$regex: ?0, \$options: 'i' }, 'genre': { \$in: ['CHILDREN'] } }")
        fun findByTitleContainsForChildren(title: String): List<Serie>

        // Search series by release date
        @Query("{ 'releaseDate': { \$gte: { \$date: '?0-01-01' }, \$lt: { \$date: '?0-12-31' } } }")
        fun findByReleaseYear(year: Int): List<Serie>

        // Método que busca filmes pela data de lançamento e que tenham o gênero 'children'
        @Query("{ \$and: [ { 'releaseDate': ?0 }, { 'genre': 'CHILDREN' } ] }")
        fun findByReleaseYearAndChildren(year: Int): List<Serie>

        // Search movies by releaseDate range
        @Query("{ 'releaseDate': { \$gte: { \$date: '?0-01-01' }, \$lt: { \$date: '?1-12-31' } } }")
        fun findByReleaseYearRange(startYear: Int, endYear: Int): List<Serie>

        // Search movies by releaseDate range and genre
        @Query("{ 'releaseDate': { \$gte: { \$date: '?0-01-01' }, \$lt: { \$date: '?1-12-31' } }, 'genres': 'CHILDREN' }")
        fun findByReleaseYearRangeAndChildrenGenre(startYear: Int, endYear: Int): List<Serie>

        // Search series by genre
        @Query("{ 'genre': { \$in: ?0 } }")
        fun findByGenre(genres: List<Genre>): List<Serie>

        // Método que busca series por gênero e filtra apenas aqueles que contêm 'children'
        @Query("{ \$and: [ { 'genre': { \$in: ?0 } }, { 'genre': 'CHILDREN' } ] }")
        fun findByGenreAndChildren(genres: List<Genre>): List<Serie>

        // Método específico para buscar todas as series com gênero 'children'
        @Query("{ 'genre': 'CHILDREN' }")
        fun findByChildrenGenre(): List<Serie>

        // Endpoints usage examples:
        // GET /series/searchByGenre?genres=Action,Drama
        // GET /series/searchByTitle?title=nar
}