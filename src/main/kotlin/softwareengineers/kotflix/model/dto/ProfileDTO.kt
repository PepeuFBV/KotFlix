package softwareengineers.kotflix.model.dto

import com.fasterxml.jackson.annotation.JsonProperty
import softwareengineers.kotflix.model.entity.h2.Account

class ProfileDTO {

    data class Request (
        @JsonProperty("account") val account: Account
    )

    data class Response (
        @JsonProperty("id") val id: Long,
        @JsonProperty("name") val name: String,
        @JsonProperty("image") val image: String,
        @JsonProperty("isChildProfile") val isChildProfile: Boolean
    )

}