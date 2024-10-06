package softwareengineers.kotflix.model.entity.h2

import com.fasterxml.jackson.annotation.JsonFormat
import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate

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
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    var creationDate: String,

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    var expirationDate: LocalDate = LocalDate.now().plusMonths(1),

    @field:NotBlank(message = "Informe o método de pagamento")
    var payment: String? = "pending",

    @OneToMany(mappedBy = "account", cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    var profiles: List<Profile> = mutableListOf(),

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    var user: User
) { // Sobrescreve o método toString para evitar problemas com referências cíclicas
    override fun toString(): String {
        return "Account(id=$id, creationDate='$creationDate', expirationDate=$expirationDate, payment=$payment, profilesCount=${profiles.size})"
    }
}