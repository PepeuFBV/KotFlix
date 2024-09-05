package softwareengineers.kotflix.model.dto

/**
 * Classe responsável por enviar os dados de uma season para o front-end.
 * Os campos são opcionais (nullable) quando eles podem não estar presentes.
 * */
data class SeasonResponseDTO (
    var id: String,                             // O id da temporada convertido para String para facilitar a manipulação no front-end
    var episodeIds: List<String> = emptyList(), // Os ids dos episódios da temporada convertidos para String para facilitar a manipulação no front-end
    var serieId: String,                        // O id da série convertido para String para facilitar a manipulação no front-end
    var title: String,                           // O nome da temporada
    var number: Int                             // O número da temporada
)
