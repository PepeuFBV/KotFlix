package softwareengineers.kotflix.model.entity.mongo

import com.fasterxml.jackson.annotation.JsonFormat
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import jakarta.validation.constraints.*
import org.bson.types.ObjectId
import org.springframework.data.mongodb.core.mapping.Language
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

@Document(collection = "movie") // Uma entidade gerenciado pelo spring mongo db deve ter a annotation @Document no lugar de @Entity
data class Movie(
    @Id
    var id: ObjectId? = null, // mongo gerá automáticamente o id quando você inserir, não precisa se preocupar

    @field:NotBlank(message = "O filme é necessário ter um id válido!")
    var modelId: Long, // Id do filme no dataset

    @field:NotBlank(message = "O filme é necessário ter um nome válido!")
    var title: String,

    var alternativeTitle: String? = "",

    var language: String? = "",

    @field:NotBlank(message = "Dê uma descrição válida para o filme!")
    var description: String,

    @field:NotNull(message = "Defina pelo menos um gênero para o filme")
    var genre: List<String> = emptyList(),

    @field:NotNull(message = "É necessário informar a data de lançamento do filme!")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    var releaseDate: LocalDate,

    @field:Min(value = 1, message = "A duração deve ser maior que 0!")
    var duration: Int, // Armazena a duração em minutos

    var rating: String? = "",

    var score: Float? = null,

    @field:NotNull(message = "informe ao menos um diretor!")
    var directors: List<String> = emptyList(),

    @field:NotNull(message = "informe os atores!")
    var actors: List<String> = emptyList(),

    @field:NotBlank(message = "informe a URL da imagem do filme")
    var posterUrl: String? = null,

    @field:NotBlank(message = "O filme precisa ter uma url!")
    var videoUrl: String? = null,

    @field:NotBlank(message = "Forneça a imagem de exibição do filme")
    var imageUrl: String? = null
)