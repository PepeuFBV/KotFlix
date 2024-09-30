package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

class ProfileDTO {

    data class Request (
        @field:NotNull(message = "A conta é obrigatória")
        @JsonProperty("accountId") val accountId: Long,
        @field:NotBlank(message = "O nome é obrigatório")
        @JsonProperty("name") val name: String,
        @field:NotBlank(message = "A imagem é obrigatória")
        @JsonProperty("image") val image: String,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean
    )

    data class RequestByToken(
        @field:NotBlank(message = "O token é obrigatório")
        @JsonProperty("token") val token: String,
        @field:NotBlank(message = "O nome é obrigatório")
        @JsonProperty("name") val name: String,
        @JsonProperty("image") val image: String,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean
    )

    data class Response (
        @JsonProperty("id") val id: Long,
        @JsonProperty("name") val name: String,
        @JsonProperty("image") val image: String,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean,
        @JsonProperty("logged") val logged: Boolean
    )

}