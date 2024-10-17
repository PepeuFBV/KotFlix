package softwareengineers.kotflix.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.core.user.DefaultOAuth2User
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.service.UserService

@Component
class OAuth2SuccessHandler @Autowired constructor(
    private val userService: UserService
) : AuthenticationSuccessHandler {

    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication
    ) {
        val principal = authentication.principal as DefaultOAuth2User
        val email = principal.attributes["email"] as String

        val existingUser = userService.getByEmail(email)
        val token: String

        if (existingUser == null) {
            val newUser = User(
                email = email,
                pass = "",
                hasConfirmedEmail = true,
                hasConfirmedPayment = false,
                roles = setOf("User")
            )
            userService.register(newUser)
            token = userService.authenticateAndGenerateToken(newUser).body!!.token
        } else {
            token = userService.authenticateAndGenerateToken(existingUser).body!!.token
        }

        // Redireciona para o frontend com o token na URL
        response.sendRedirect("http://localhost:3000/auth/google/callback?token=$token")
    }
}