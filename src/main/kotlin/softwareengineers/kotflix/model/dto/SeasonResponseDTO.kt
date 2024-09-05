package softwareengineers.kotflix.model.dto

data class SeasonResponseDTO (
    var id: String,
    var episodeIds: List<String> = emptyList(),
    var serieId: String,
    var title: String,
    var number: Int
)
