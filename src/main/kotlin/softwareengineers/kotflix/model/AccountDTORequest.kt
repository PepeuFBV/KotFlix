package softwareengineers.kotflix.model

import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

// Request é o que o front vai enviar para o servidor, logo, aqui é preciso ser feita as devidas verificações

data class AccountDTORequest (@JsonProperty("email")
                              @NotBlank
                              @Email(message = "Email should be valid")
                              @Size(max = 254, message = "Email length must be 254 characters or less") var email: String,
                              @JsonProperty("creationDate") var creationDate: String
)