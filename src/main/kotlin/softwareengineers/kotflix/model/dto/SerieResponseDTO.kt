package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonFormat

/**
 * Classe responsável por enviar os dados de uma serie para o front-end.
 * Os campos são opcionais (nullable) quando eles podem não estar presentes.
 * */
data class SerieResponseDTO (
    var id: String,                                 // Identificador único da série
    var seasonIds: List<String> = emptyList(),      // Lista de identificadores únicos das temporadas
    var title: String,                              // Título da série
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    var releaseDate: String,                        // Data de lançamento
    var genre: List<String>,                        // Gênero da série
    var description: String,                        // Descrição da série
    var director: List<String>,                     // Diretor(es) da série
    var actors: List<String>,                       // Atores principais da série
    var videoUrl: String = "",                     // URL do vídeo de apresentação da série
    var imageUrl: String = ""                      // URL da imagem de capa da série
)