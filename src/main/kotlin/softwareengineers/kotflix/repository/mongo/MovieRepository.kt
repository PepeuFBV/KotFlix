package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.Aggregation
import softwareengineers.kotflix.model.entity.mongo.Movie
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import softwareengineers.kotflix.utils.Genre

interface MovieRepository : MongoRepository<Movie, ObjectId> {

    // Search movies by modelId
    @Query("{ 'modelId': ?0 }")
    fun findByModelId(modelId: Long): Movie?

    // Search movies by title
    // { 'title': { \$regex: ?0, \$options: 'i' } }
    // title: is the field we want to search
    // \$regex: is a MongoDB operator that allows searching by regular expressions
    // ?0: is the first parameter passed to the findByTitleContains method
    // \$options: 'i' is an option that makes the search case-insensitive, i.e., it does not differentiate between uppercase and lowercase
    // The findByTitleContains method receives a string and returns a list of movies that contain the string in the title
    @Query("{ 'title': { \$regex: ?0, \$options: 'i' } }")
    fun findByTitleContains(title: String): List<Movie>

    // Search movies by releaseDate
    @Query("{ 'releaseDate': { \$gte: { \$date: '?0-01-01' }, \$lt: { \$date: '?0-12-31' } } }")
    fun findByReleaseYear(year: Int): List<Movie>

    // Search movies by releaseDate range
    @Query("{ 'releaseDate': { \$gte: { \$date: '?0-01-01' }, \$lt: { \$date: '?1-12-31' } } }")
    fun findByReleaseYearRange(startYear: Int, endYear: Int): List<Movie>

    // Search movies by releaseDate range and genre
    @Query("{ 'releaseDate': { \$gte: { \$date: '?0-01-01' }, \$lt: { \$date: '?1-12-31' } }, 'genres': 'CHILDREN' }")
    fun findByReleaseYearRangeAndChildrenGenre(startYear: Int, endYear: Int): List<Movie>

    // Metodo que busca filmes pela data de lançamento e que tenham o genero 'children'
    @Query("{ \$and: [ { 'releaseDate': ?0 }, { 'genre': 'CHILDREN' } ] }")
    fun findByReleaseYearAndChildren(year: Int): List<Movie>

    // Query to search movies by genre
    // { 'genre': { \$in: ?0 } }
    // genre: is the field we want to search
    // \$in: is a MongoDB operator that checks if the field is contained in a list
    // ?0: is the first parameter passed to the findByGenre method
    // The findByGenre method receives a list of genres and returns a list of movies that contain at least one of the genres in the list
    @Query("{ 'genre': { \$in: ?0 } }")
    fun findByGenre(genres: List<String>, pageable: Pageable): List<Movie>

    // Metodo que busca filmes por gênero e filtra apenas aqueles que contêm 'children'
    @Query("{ \$and: [ { 'genre': { \$in: ?0 } }, { 'genre': 'CHILDREN' } ] }")
    fun findByGenreAndChildren(genres: List<String>, pageable: Pageable): List<Movie>

    // Metodo que busca filmes pelo título e verifica se o gênero é 'children'
    @Query("{ 'title': { \$regex: ?0, \$options: 'i' }, 'genre': { \$in: ['CHILDREN'] } }")
    fun findByTitleContainsForChildren(title: String): List<Movie>

    // finds by title and checks if the rating is 'False'
    @Query("{ 'title': { \$regex: ?0, \$options: 'i' }, 'rating': 'False' }")
    fun findByTitleContainsAndRatingFalse(title: String): List<Movie>

    // find by director adn checks if the rating is 'False'
    @Query("{ 'director': { \$in: ?0 }, 'rating': 'False' }")
    fun findByDirectorAndRatingFalse(director: List<String>): List<Movie>

    // Metodo específico para buscar filmes com gênero 'children'
    @Query("{ 'genre': 'CHILDREN' }")
    fun findByChildrenGenre(): List<Movie>

    // Metodo que busca um filme aleatório
    @Aggregation("{ \$sample: { size: 1 } }")
    fun findRandomMovie(): Movie?

    // Metodo que busca os 20 filmes com os maiores scores
    @Query(value = "{}", sort = "{ 'score': -1 }")
    fun findTopMoviesByScore(pageable: Pageable): List<Movie>

    // Metodo que busca filmes por um ator específico
    @Query("{ 'actors': { \$in: ?0 } }")
    fun findByActors(actor: List<String>): List<Movie>

    // Metodo que busca filmes por um diretor específico
    @Query("{ 'director': { \$in: ?0 } }")
    fun findByDirectors(director: List<String>): List<Movie>

    // Metodo que busca um filme aleatório com o genero 'children'
    @Aggregation(
        "{ \$match: { 'genre': 'CHILDREN' } }",
        "{ \$sample: { size: 1 } }"
    )
    fun findRandomChildrenMovie(): Movie?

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