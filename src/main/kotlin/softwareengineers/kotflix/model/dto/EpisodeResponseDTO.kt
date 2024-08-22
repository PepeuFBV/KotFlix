package softwareengineers.kotflix.model.dto

/**
 * Classe responsável por enviar os dados de um episódio para o front-end.
 * Os campos são opcionais (nullable) quando eles podem não estar presentes.
 */
data class EpisodeResponseDTO (
    var id: String,             // O id do episódio convertido para String para facilitar a manipulação no front-end
    var seasonId: String,       // O id da temporada convertido para String para facilitar a manipulação no front-end
    var title: String,          // O título do episódio
    var duration: Int,          // A duração do episódio (Em minutos)
    var description: String,    // A descrição do episódio
    var number: Int,            // O número do episódio
    var imageUrl : String = "",     // A URL da imagem do episódio (Opcional)
    var videoUrl: String = ""       // A URL do vídeo do episódio (Opcional)
)
