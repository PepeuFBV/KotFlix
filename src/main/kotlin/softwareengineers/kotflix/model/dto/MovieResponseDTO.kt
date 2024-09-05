package softwareengineers.kotflix.model.dto

data class MovieResponseDTO(
    val id: String,             // May be an ObjectId
    val title: String,
    val description: String,
    val genre: List<String>,
    val releaseDate: String,
    val duration: Int,         // In minutes
    val rating: String?,
    val director: List<String>,
    val actors: List<String>,
    val posterUrl: String = "",
    val videoUrl: String = "",
    val imageUrl: String = ""
)
