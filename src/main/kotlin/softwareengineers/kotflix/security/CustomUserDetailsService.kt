package softwareengineers.kotflix.security

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Service
import softwareengineers.kotflix.service.UserService
import softwareengineers.kotflix.model.dto.UserDTO

@Service
class CustomUserDetailsService @Autowired constructor(
    private val userService: UserService
) : UserDetailsService {

    override fun loadUserByUsername(email: String): UserDetails {
        val user = userService.findByEmail(UserDTO.RequestEmail(email)).body ?: throw RuntimeException("Usuário não encontrado!")

        // converte para UserDetails do Spring Security
        return org.springframework.security.core.userdetails.User.builder()
            .username(user.email)
            .password(user.password)
            .authorities(user.email) // todo: adicionar roles
            .build()
    }
}