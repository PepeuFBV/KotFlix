package softwareengineers.kotflix.model

import com.fasterxml.jackson.annotation.JsonProperty

// Já o response, é o que saí do serve para o cliente, e como os dados no servidor estão verificados
// não precisa re-verificar!

data class AccountDTOResponse(
    @JsonProperty("id") var id: Long,
    @JsonProperty("email") var email: String,
    @JsonProperty("creationDate") var creationDate: String
)