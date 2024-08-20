package softwareengineers.kotflix.model.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import com.fasterxml.jackson.annotation.JsonProperty

class UserDTO {

    data class Request (
        @field:Email(message = "Email inválido")
        @field:NotBlank(message = "O email é obrigatório")
        var email: String,

        @field:NotBlank(message = "A senha é obrigatória")
        var password: String
    )

    data class ExistsRequest (
        @field:Email(message = "Email inválido")
        @field:NotBlank(message = "O email é obrigatório")
        var email: String
    )

    data class RequestCode (
        @field:Email(message = "Email inválido")
        @field:NotBlank(message = "O email é obrigatório")
        var email: String,

        @field:NotBlank(message = "A senha é obrigatória")
        var password: String,

        @field:NotBlank(message = "O código é obrigatório")
        var code: String
    )

    data class Response (
        @JsonProperty("account") val account: AccountDTO.Response
    )

    data class Token (
        @JsonProperty("token") val token: String,
        @JsonProperty("hasPaymentMethod") val hasPaymentMethod: Boolean
    )
}