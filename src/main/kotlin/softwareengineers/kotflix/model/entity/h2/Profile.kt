package softwareengineers.kotflix.model.entity.h2

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank

@Entity(name = "profile")
data class Profile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:NotBlank(message = "Insira um nome para o perfil")
    var name: String,

    var image: String,

    var isChildProfile: Boolean = false,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", referencedColumnName = "id")
    var account: Account
)