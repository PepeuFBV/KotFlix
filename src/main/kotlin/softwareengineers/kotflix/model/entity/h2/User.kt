package softwareengineers.kotflix.model.entity.h2

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Entity(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:Email(message = "Email inválido")
    @field:NotBlank(message = "Email não pode ser vazio")
    @Column(unique = true)
    var email: String,

    @field:Size(min = 8, message = "A Senha deve ter, no mínimo, 8 dígitos")
    @field:NotBlank(message = "Senha não pode ser vazia")
    var password: String,

    @OneToOne(mappedBy = "user", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var account: Account? = null
)