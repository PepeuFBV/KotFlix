package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonFormat

data class MovieResponseDTO(
     val id: String?,             // Aqui pode ser um ObjectId
     var modelId: Long,
     var alternativeTitle: String?,
     var language: String?,
     val title: String,
     val description: String,
     val genre: List<String>,    // Mapeou os objetos Enuns para strings, facilitar a vida do coleguinha do front
     var directors: List<String>,
     var actors: List<String>,
     val rating: String?,
     val score: Float?,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
     val releaseDate: String,    // Convertendo a data que estava como LocalData para string facilitando a vida do animador de botão
    val duration: Int,                   // O tempo eu vou enviar em minutos
    val posterUrl: String = "",          // Pode ser nulo, visando a possibilidade de ter filmes com dados cadastrados, mas sem o vídeo por falta de espaço.
     val videoUrl: String = "",  // Pode ser nulo, visando a possibilidade de ter filmes com dados cadastrados, mas sem o vídeo por falta de espaço.
     val imageUrl: String = ""   // Pode ser nulo, visando a possibilidade de ter filmes com dados cadastrados, mas sem o vídeo por falta de espaço.
)