package softwareengineers.kotflix.model.entity.mongo

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.springframework.data.annotation.Id
import org.bson.types.ObjectId
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "episode")
data class Episode (
    @Id
    var id: ObjectId? = null,

    @field:NotBlank(message = "O episódio precisa pertencer a uma temporada!")
    var seasonId: ObjectId,

    @field:NotBlank(message = "O episódio é necessário ter um nome válido!")
    var title: String,

    @field:Min(value = 1, message = "A duração deve ser maior que 0!")
    var duration: Int,

    @field:NotBlank(message = "Dê uma descrição válida para o episódio!")
    var description: String,

    @field:Min(value = 1, message = "O episódio deve ter um número válido!")
    var number: Int,

    @field:NotBlank(message = "informe a URL da imagem do episódio")
    var imageUrl : String? = null,

    @field:NotBlank(message = "O episódio precisa ter uma url!")
    var videoUrl: String? = null
)
