package softwareengineers.kotflix.security

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import softwareengineers.kotflix.service.UserService
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

@Component
class RequestFilter @Autowired constructor(
    private val service: UserService,
) : OncePerRequestFilter() {

    private val logger = LoggerFactory.getLogger(RequestFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        chain: FilterChain
    ) {
        val authorizationHeader = request.getHeader("Authorization")

        var token: String? = null
        var email: String? = null

        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            token = authorizationHeader.substring(7)
            email = service.jwtUtil().extractAllClaims(response, token)["sub"]?.toString()
            logger.info("Email extracted from token: $email")

            if (email != null && SecurityContextHolder.getContext().authentication == null) {
                val userDetails = service.loadUserByUsername(email)
                logger.info("UserDetails loaded for email: $email")

                if (service.jwtUtil().validateToken(response, token, userDetails.username)) {
                    val authenticationToken = UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.authorities
                    )
                    authenticationToken.details = WebAuthenticationDetailsSource().buildDetails(request)
                    SecurityContextHolder.getContext().authentication = authenticationToken
                    logger.info("Authentication set for user: $email with authorities: ${userDetails.authorities}")
                } else {
                    logger.warn("Token validation failed for user: $email")
                    throw ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid Username or Token is expired")
                }
            }
        } else {
            logger.debug("Authorization header is missing or does not start with Bearer")
        }

        chain.doFilter(request, response)
    }
}