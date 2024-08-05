package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonProperty
import softwareengineers.kotflix.model.entity.Profile
import softwareengineers.kotflix.model.entity.User

class AccountDTO {

    data class Request(
        @JsonProperty("user") var user: User
    )

    data class Response(
        @JsonProperty("id") val id: Long,
        @JsonProperty("creationDate") val creationDate: String,
        @JsonProperty("payment") val payment: String,
        @JsonProperty("profiles") val profiles: List<ProfileDTO.Response>
    )

}