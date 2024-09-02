package softwareengineers.kotflix.model.entity.h2

import jakarta.persistence.*
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

@Entity(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:Email(message = "Email inválido")
    @field:NotBlank(message = "Email não pode ser vazio")
    @Column(unique = true)
    var email: String,

    // no mínimo 8 dígitos, um número, uma letra e um símbolo especial
    @field:Size(min = 8, message = "A Senha deve ter, no mínimo, 8 dígitos")
    @field:NotBlank(message = "Senha não pode ser vazia")
    var password: String,

    @Column
    var tempCode: String? = null,

    @Column
    var codeExpiration: LocalDateTime? = null,

    @Column
    var token: String = 123456.toString(),

    @OneToOne(mappedBy = "user", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var account: Account? = null,

    @Column
    var token: String? = null,

    @Column
    var tempCode: String? = null,

    @Column
    var codeExpiration: LocalDateTime? = null,

    @Column
    var hasCofirmedEmail: Boolean? = false,

    @Column
    var hasConfirmedPayment: Boolean? = false
)