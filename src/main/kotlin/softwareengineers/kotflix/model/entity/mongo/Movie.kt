package softwareengineers.kotflix.model.entity.mongo

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import jakarta.validation.constraints.*
import org.bson.types.ObjectId
import softwareengineers.kotflix.utils.Genre
import java.time.LocalDate

@Document(collection = "movie") // @Document for MongoDB
data class Movie(
    @Id
    var id: ObjectId? = null, // MongoDB already generates an ID

    @field:NotBlank(message = "O filme é necessário ter um nome válido!")
    var title: String,

    @field:NotBlank(message = "Dê uma descrição válida para o filme!")
    var description: String,

    @field:NotNull(message = "Defina pelo menos um gênero para o filme")
    var genre: List<Genre> = emptyList(),

    @field:NotNull(message = "É necessário informar a data de lançamento do filme!")
    var releaseDate: LocalDate,

    @field:Min(value = 1, message = "A duração deve ser maior que 0!")
    var duration: Int,

    var rating: String? = null,

    @field:NotNull(message = "informe ao menos um diretor!")
    var director: List<String> = emptyList(),

    @field:NotNull(message = "informe os atores!")
    var actors: List<String> = emptyList(),

    @field:NotBlank(message = "informe a URL da imagem do filme")
    var posterUrl: String? = null,

    @field:NotBlank(message = "O filme precisa ter uma url!")
    var videoUrl: String? = null,

    @field:NotBlank(message = "Forneça a imagem de exibição do filme")
    var imageUrl: String? = null
)