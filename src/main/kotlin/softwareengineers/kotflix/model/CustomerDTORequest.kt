package softwareengineers.kotflix.model

import com.fasterxml.jackson.annotation.JsonProperty

data class CustomerDTORequest (
    @JsonProperty("name") var name: String,
    @JsonProperty("description") var description: String,
    @JsonProperty("done") var done: Boolean
)