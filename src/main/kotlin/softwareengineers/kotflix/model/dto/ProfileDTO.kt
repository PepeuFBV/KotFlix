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
        @field:NotNull(message = "A imagem é obrigatória")
        @JsonProperty("image") val image: Int,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean
    )

    data class RequestProfile (
        @field:NotNull(message = "O id do perfil é obrigatório")
        @JsonProperty("id") val id: Long,
        @field:NotBlank(message = "O nome é obrigatório")
        @JsonProperty("name") val name: String,
        @field:NotNull(message = "A imagem é obrigatória")
        @JsonProperty("image") val image: Int,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean
    )

    data class RequestName (
        @field:NotNull(message = "O id do perfil é obrigatório")
        @JsonProperty("id") val id: Long,
        @field:NotBlank(message = "O nome é obrigatório")
        @JsonProperty("name") val name: String
    )

    data class RequestImage (
        @field:NotNull(message = "O id do perfil é obrigatório")
        @JsonProperty("id") val id: Long,
        @field:NotNull(message = "A imagem é obrigatória")
        @JsonProperty("image") val image: Int
    )

    data class RequestIsChildProfile (
        @field:NotNull(message = "O id do perfil é obrigatório")
        @JsonProperty("id") val id: Long,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean
    )

    data class Response (
        @JsonProperty("id") val id: Long,
        @JsonProperty("name") val name: String,
        @JsonProperty("image") val image: Int,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean,
        @JsonProperty("logged") val logged: Boolean
    )
}