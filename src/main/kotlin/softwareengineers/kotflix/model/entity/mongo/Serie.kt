package softwareengineers.kotflix.model.entity.mongo

import com.fasterxml.jackson.annotation.JsonFormat
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.bson.types.ObjectId
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

@Document(collection = "serie")
data class Serie (
    @Id
    var id: ObjectId? = null,

    @field:NotBlank(message = "A serie precisa ter um id válido!")
    var modelId: Long, // Id do filme no dataset

    var alternativeTitle: String? = "",

    var language: String? = "",

    var seasonIds: List<ObjectId> = emptyList(),

    @field:NotBlank(message = "A série é necessário ter um nome válido!")
    var title: String,

    @field:NotBlank(message = "Dê uma descrição válida para a série!")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    var releaseDate: LocalDate,

    @field:NotNull(message = "Defina pelo menos um gênero para a série")
    var genre: List<Genre> = emptyList(),

    var rating: String? = "",

    var score: Float? = null,

    @field:NotNull(message = "informe a descrição!")
    var description: String,

    @field:NotNull(message = "informe ao menos um diretor!")
    var directors: List<String> = emptyList(),

    @field:NotNull(message = "informe os atores!")
    var actors: List<String> = emptyList(),

    @field:NotBlank(message = "O filme precisa ter uma url!")
    var videoUrl: String? = null,

    @field:NotBlank(message = "Forneça a imagem de exibição do filme")
    var imageUrl: String? = null
)