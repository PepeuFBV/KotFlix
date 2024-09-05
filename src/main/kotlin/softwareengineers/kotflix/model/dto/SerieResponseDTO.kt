package softwareengineers.kotflix.model.dto

data class SerieResponseDTO (
    var id: String,
    var seasonIds: List<String> = emptyList(),
    var title: String,
    var releaseDate: String,
    var genre: List<String>,
    var description: String,
    var director: List<String>,
    var actors: List<String>,
    var videoUrl: String = "",
    var imageUrl: String = ""
)
