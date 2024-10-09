package softwareengineers.kotflix.model.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.Instant

class UserDTO {

    data class Request (
        @field:Email(message = "Invalid email")
        @field:NotBlank(message = "Email is mandatory")
        var email: String,

        @field:NotBlank(message = "Password is mandatory")
        var password: String
    )

    data class RequestCode (
        var token: String,
        var code: Int
    )

    data class RequestCodeEmail (
        @field:Email(message = "Invalid email")
        @field:NotBlank(message = "Email is mandatory")
        var email: String,
        var code: Int
    )

    data class RequestEmail (
        @field:Email(message = "Invalid email")
        @field:NotBlank(message = "Email is mandatory")
        var email: String
    )

    data class RequestPayment (
        var token: String,
        @field:NotBlank(message = "Payment method is mandatory")
        var payment: String
    )

    data class RequestToken (
        @JsonProperty("token") val token: String
    )

    data class RequestChangePassword (
        @field:NotBlank(message = "Token is mandatory")
        var token: String,
        @field:NotBlank(message = "Password is mandatory")
        var password: String
    )

    data class DebugResponse (
        @JsonProperty("id") val id: Long,
        @JsonProperty("email") var email: String,
        @JsonProperty("password") var password: String,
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

    data class ResponseCode (
        @JsonProperty("sentToEmail") val sentToEmail: Int
    )

    data class Token (
        @JsonProperty("token") val token: String, // o valor do token
        @JsonProperty("issuer") val issuer: String, // quem enviou
        @JsonProperty("subject") val subject: String, // usuário
        @JsonProperty("issuedAt") val issuedAt: String, // data de criação
        @JsonProperty("expiresAt") val expiresAt: String, // data de expiração do token
        @JsonProperty("claims") val claims: Map<String, Any> // claims personalizadas
    )

}