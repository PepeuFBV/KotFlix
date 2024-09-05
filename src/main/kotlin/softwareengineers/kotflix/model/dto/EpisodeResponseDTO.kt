package softwareengineers.kotflix.model.dto

data class EpisodeResponseDTO (
    var id: String,
    var seasonId: String,
    var title: String,
    var duration: Int,          // In minutes
    var description: String,
    var number: Int,
    var imageUrl : String = "",     // Episode image URL
    var videoUrl: String = ""       // Episode video URL
)
