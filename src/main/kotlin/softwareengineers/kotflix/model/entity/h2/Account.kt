package softwareengineers.kotflix.model.entity.h2

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

// Account refere-se a uma conta do sistema
// Contém informações como data de criação, pagamento, perfis e pertence usuário
// Então, um usuário possuí uma conta
// Que por sua vez, uma conta possuí vários perfis

@Entity(name = "account")
data class Account(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:NotNull(message = "Informe a data de criação")
    var creationDate: String,

    @field:NotBlank(message = "Informe o método de pagamento")
    var payment: String? = "pending",

    @OneToMany(mappedBy = "account", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var profiles: List<Profile> = mutableListOf(),

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var user: User
)