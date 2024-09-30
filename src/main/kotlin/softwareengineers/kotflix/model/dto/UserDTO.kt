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

    data class RequestCode (
        var token: String,
        var code: Int
    )

    data class RequestProfile (
        @JsonProperty("token") val token: String,
        @JsonProperty("profileId") val profileId: Long
    )

    data class RequestCodeEmail (
        @field:Email(message = "Email inválido")
        @field:NotBlank(message = "O email é obrigatório")
        var email: String,
        var code: Int
    )

    data class RequestEmail (
        @field:Email(message = "Email inválido")
        @field:NotBlank(message = "O email é obrigatório")
        var email: String
    )

    data class RequestPayment (
        var token: String,
        @field:NotBlank(message = "O método de pagamento é obrigatório")
        var payment: String
    )

    data class RequestToken (
        @JsonProperty("token") val token: String,
    )

    data class RequestSettings (
        @JsonProperty("token") val token: String,
        @JsonProperty("profileId") val profileId: Long,
    )

    data class RequestChangePassword (
        @field:NotBlank(message = "O token é obrigatório")
        var token: String,
        @field:NotBlank(message = "A senha é obrigatória")
        var password: String
    )

    data class DebugResponse (
        @JsonProperty("id") val id: Long,
        @JsonProperty("email") var email: String,
        @JsonProperty("password") var password: String,
        @JsonProperty("token") val token: String,
        @JsonProperty("tempCode") val tempCode: String,
        @JsonProperty("codeExpiration") val codeExpiration: String,
        @JsonProperty("hasConfirmedEmail") val hasConfirmedEmail: Boolean,
        @JsonProperty("hasConfirmedPayment") val hasConfirmedPayment: Boolean,
        @JsonProperty("account") val account: AccountDTO.Response,
    )

    data class Response (
        @JsonProperty("id") val id: Long,
        @JsonProperty("email") var email: String?,
        @JsonProperty("account") val account: AccountDTO.Response?
    )

    data class SettingsResponse (
        @JsonProperty("hasConfirmedPayment") val hasConfirmedPayment: Boolean,
        @JsonProperty("profile") val profile: ProfileFullResponse,
        @JsonProperty("profiles") val profiles: List<ProfileFullResponse>
    )

    data class ProfileResponse (
        @JsonProperty("id") val id: Long,
        @JsonProperty("name") val name: String,
        @JsonProperty("image") val image: String
    )

    data class ProfileFullResponse (
        @JsonProperty("id") val id: Long,
        @JsonProperty("name") val name: String,
        @JsonProperty("image") val image: String,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean
    )

    data class ResponseCode (
        @JsonProperty("sentToEmail") val sentToEmail: Int
    )

    data class Token (
        @JsonProperty("token") val token: String,
        @JsonProperty("hasConfirmedEmail") val hasConfirmedEmail: Boolean,
        @JsonProperty("hasConfirmedPayment") val hasConfirmedPayment: Boolean
    )

    data class TokenResponse (
        @JsonProperty("token") val token: String
    )

}