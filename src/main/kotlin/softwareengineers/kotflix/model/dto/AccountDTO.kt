package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank
import softwareengineers.kotflix.model.entity.h2.User

class AccountDTO {

    data class Request(
        @field:NotBlank(message = "A data de criação é obrigatória")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @JsonProperty("creationDate") var creationDate: String,
        @field:NotBlank(message = "O método de pagamento é obrigatório")
        @NotBlank @JsonProperty("payment") var payment: String,
        @JsonProperty("profiles") var profiles: List<ProfileDTO.Request>,
        @JsonProperty("user") var user: User
    )

    data class CreateRequest( // Para criação de uma nova conta, não é necessário passar os perfis, eles serão criados posteriormente
        @field:NotBlank(message = "A data de criação é obrigatória")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @JsonProperty("creationDate") var creationDate: String,
        @field:NotBlank(message = "O método de pagamento é obrigatório")
        @JsonProperty("payment") var payment: String,
        @JsonProperty("user") var user: User
    )

    data class Response(
        @JsonProperty("id") val id: Long,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @JsonProperty("creationDate") val creationDate: String,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @JsonProperty("expirationDate") val expirationDate: String,
        @JsonProperty("payment") val payment: String,
        @JsonProperty("profiles") val profiles: List<ProfileDTO.Response>
    )
}