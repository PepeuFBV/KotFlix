package softwareengineers.kotflix.model

import com.fasterxml.jackson.annotation.JsonProperty

data class AccountDTORequest (
    @JsonProperty("email") var email: String,
    @JsonProperty("creationDate") var creationDate: String
)