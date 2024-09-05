package softwareengineers.kotflix.model.entity.mongo

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import org.bson.types.ObjectId
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "season")
data class Season(
    @Id
    var id: ObjectId? = null,

    var episodeIds: List<ObjectId> = emptyList(),

    @field:NotBlank(message = "A temporada precisa pertencer a uma série!")
    var serieId: ObjectId,

    @field:NotBlank(message = "A temporada é necessário ter um nome válido!")
    var title: String,

    @field:Min(value = 1, message = "A temporada deve ter um número válido!")
    var number: Int
)
