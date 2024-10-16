package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service

@Service
class MediaService @Autowired constructor(
    private val movieService: MovieService,
    private val serieService: SerieService)
{
    fun findGeneralMedia(title: String, isChildren: Boolean): List<Any> {
        require(title.isNotBlank()) { "O título do filme ou série não pode estar em branco." }

        val movies = movieService.findMoviesByTitle(title, isChildren)
        val series = serieService.findSeriesByTitle(title, isChildren)
        val moviesByActors = movieService.findMoviesByActors(title, isChildren)
        val seriesByActors = serieService.findSeriesByActors(title, isChildren)
        val moviesByDirectors = movieService.findMoviesByDirectors(title, isChildren)
        val seriesByDirectors = serieService.findSeriesByDirectors(title, isChildren)

        val mediaList = mutableListOf<Any>()
        mediaList.addAll(movies)
        mediaList.addAll(series)
        mediaList.addAll(moviesByActors)
        mediaList.addAll(seriesByActors)
        mediaList.addAll(moviesByDirectors)
        mediaList.addAll(seriesByDirectors)

        return mediaList.distinct() // Para evitar duplicatas
    }
}