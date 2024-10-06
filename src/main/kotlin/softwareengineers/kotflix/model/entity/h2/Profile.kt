package softwareengineers.kotflix.model.entity.h2

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank

// Profile refere-se a um perfil de uma conta
// Contém informações como nome, imagem, se é um perfil de criança e pertence a uma conta
// Então, uma conta possuí vários perfis

@Entity(name = "profile")
data class Profile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @field:NotBlank(message = "Insira um nome para o perfil")
    var name: String,

    var image: Int,

    var isChildProfile: Boolean = false,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", referencedColumnName = "id")
    var account: Account,

    var logged: Boolean = false
) { // Sobrescreve o método toString para evitar problemas com referências cíclicas
    override fun toString(): String {
        return "Profile(id=$id, name='$name', image=$image, isChildProfile=$isChildProfile)"
    }
}