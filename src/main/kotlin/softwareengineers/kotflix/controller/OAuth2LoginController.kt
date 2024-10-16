package softwareengineers.kotflix.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.user.DefaultOAuth2User
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.repository.h2.UserRepository
import softwareengineers.kotflix.service.UserService

@CrossOrigin(origins = ["*"])
@Controller
class OAuth2LoginController @Autowired constructor(
    private val userRepository: UserRepository,
    private val userService: UserService
) {

    @GetMapping("/auth/google/callback")
    fun handleGoogleCallback(authentication: Authentication): String {
        val principal = authentication.principal as DefaultOAuth2User
        val email = principal.attributes["email"] as String

        val existingUser = userRepository.findByEmail(email)
        val token: String

        if (existingUser == null) {
            val newUser = User(
                email = email,
                pass = "",
                roles = setOf("User"),
                hasConfirmedEmail = true,
                hasConfirmedPayment = false
            )
            userRepository.save(newUser)

            token = userService.authenticateAndGenerateToken(newUser).body!!.token
        } else {
            token = userService.authenticateAndGenerateToken(existingUser).body!!.token
        }

        return "redirect:http://localhost:3000/auth/google/callback?token=$token"
    }
}