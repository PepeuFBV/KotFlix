package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonFormat

data class SerieResponseDTO(
     val id: String,                                                 // Identificador único da série
     var modelId: Long,                                              // Identificador do modelo da série
     var alternativeTitle: String?,                                  // Título alternativo da série
     var language: String?,                                          // Idioma da série
     @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")     // Formato da data
     val releaseDate: String,                                        // Data de lançamento
     val genre: List<String>,                                        // Gênero da série
     val description: String,                                        // Descrição da série
     var directors: List<String>,                                     // Diretor(es) da série
     val title: String,                                              // Título da série
     val rating: String?,                                            // Classificação indicativa da série
     val score: Float?,                                              // Nota da série
     var seasonIds: List<String> = emptyList(),                               // Lista de identificadores únicos das temporadas
     var actors: List<String>,                                       // Atores principais da série
     val videoUrl: String = "",                                      // URL do vídeo de apresentação da série
     val imageUrl: String = ""                                       // URL da imagem de capa da série
)