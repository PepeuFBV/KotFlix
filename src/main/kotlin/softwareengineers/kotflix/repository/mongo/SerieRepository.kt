package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.Aggregation
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.mongo.Serie
import softwareengineers.kotflix.utils.Genre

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

        // Método que busca filmes pela data de lançamento e que tenham o genero 'children'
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

        @Aggregation("{ \$sample: { size: 1 } }")
        fun findRandomSerie(): Serie?

        // Método que busca os 20 filmes com os maiores scores
        @Query(value = "{}", sort = "{ 'score': -1 }")
        fun findTop20SerieByScore(): List<Serie>

        @Aggregation(
                "{ \$match: { 'genre': 'CHILDREN' } }",
                "{ \$sample: { size: 1 } }"
        )
        fun findRandomChildrenSerie(): Serie?

        /*
        Agregação é um processo no MongoDB que permite realizar operações em
        um conjunto de documentos e retornar resultados computados. Em vez de
        simplesmente retornar os documentos que correspondem a uma consulta,
        a agregação permite transformar os dados. Isso pode incluir:

        Filtragem de documentos.
        Agrupamento de dados por campos específicos.
        Cálculo de valores agregados (como somas, médias, contagens, etc.).
        Ordenação e projeção de campos.

        $match é um estágio no pipeline de agregação do MongoDB que filtra os documentos.
        Ele é usado para selecionar documentos que atendem a critérios específicos.
        Por exemplo, se você quiser encontrar todos os filmes que pertencem ao gênero "CHILDREN"

        $sample é outro estágio no pipeline de agregação que permite selecionar um número aleatório de documentos de um conjunto.
        Este estágio é útil quando você deseja obter uma amostra aleatória dos dados.
        */
}