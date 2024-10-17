package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

class UserDTO {

    data class Request (
        @field:Email(message = "Invalid email")
        @field:NotBlank(message = "Email is mandatory")
        var email: String,

        @field:NotBlank(message = "Password is mandatory")
        @field:Size(min = 8, message = "Password must have at least 8 characters")
        var password: String
    )

    // todo: remover, não será mais usado
    data class RequestToken(
        val token: String
    )

    data class RequestEmail (
        @field:Email(message = "Invalid email")
        @field:NotBlank(message = "Email is mandatory")
        @JsonProperty("email") var email: String
    )

    data class RequestCode (
        @field:NotBlank(message = "Code is mandatory")
        @field:Size(min = 6, max = 6, message = "Code must have 6 characters")
        @JsonProperty("code") var code: String
    )

    data class RequestEmailCode (
        @field:Email(message = "Invalid email")
        @field:NotBlank(message = "Email is mandatory")
        @JsonProperty("email") var email: String,
        @field:NotBlank(message = "Code is mandatory")
        @field:Size(min = 6, max = 6, message = "Code must have 6 characters")
        @JsonProperty("code") var code: String
    )

    data class RequestChangePassword (
        @field:NotBlank(message = "Password is mandatory")
        @field:Size(min = 8, message = "Password must have at least 8 characters")
        var password: String
    )

    data class RequestPayment (
        @field:NotBlank(message = "Payment method is mandatory")
        @JsonProperty("payment") var payment: String
    )

    data class ResponsePayment (
        @JsonProperty("payment") val payment: String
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

    data class Token (
        @JsonProperty("token") val token: String, // o valor do token
        @JsonProperty("issuer") val issuer: String, // quem enviou
        @JsonProperty("subject") val subject: String, // usuário
        @JsonProperty("issuedAt") val issuedAt: String, // data de criação
        @JsonProperty("expiresAt") val expiresAt: String, // data de expiração do token
        @JsonProperty("claims") val claims: Map<String, Any> // claims personalizadas
    )

}