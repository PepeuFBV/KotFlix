package softwareengineers.kotflix.model

import com.fasterxml.jackson.annotation.JsonProperty

data class AccountDTOResponse(
    @JsonProperty("id") var id: Long,
    @JsonProperty("email") var email: String,
    @JsonProperty("creationDate") var creationDate: String
)