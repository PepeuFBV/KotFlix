package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonFormat

// Classe responsável por enviar os dados para o front-end
// Movie não tem request porque o usuário não vai enviar nada para cá
data class MovieResponseDTO(
    val id: String?,             // Aqui pode ser um ObjectId
    val modelId: Long,
    val title: String,
    val description: String,
    val genre: List<String>,    // Mapeou os objetos Enuns para strings, facilitar a vida do coleguinha do front
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    val releaseDate: String,    // Convertendo a data que estava como LocalData para string facilitando a vida do animador de botão
    val duration: Int,          // O tempo eu vou enviar em minutos
    val rating: String?,
    val score: Float?,
    val director: List<String>,
    val actors: List<String>,
    val posterUrl: String = "", // Pode ser nulo, visando a possibilidade de ter filmes com dados cadastrados, mas sem o vídeo por falta de espaço.
    val videoUrl: String = "",  // Pode ser nulo, visando a possibilidade de ter filmes com dados cadastrados, mas sem o vídeo por falta de espaço.
    val imageUrl: String = ""   // Pode ser nulo, visando a possibilidade de ter filmes com dados cadastrados, mas sem o vídeo por falta de espaço.
)