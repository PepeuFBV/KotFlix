package softwareengineers.kotflix.security

import io.jsonwebtoken.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Component
class JWT @Autowired constructor(
    private val securityConfig: SecurityConfig,
) {

    fun extractEmail(token: String): String {
        return extractAllClaims(token)["sub"].toString()
    }

    fun generateToken(claims: Map<String, Any>): Map<String, Any> {
        val today = LocalDate.now()

        // define a data de expiração para o dia 5 do mês seguinte
        val expiration =
            if (today.dayOfMonth > 5) today.plusMonths(1).withDayOfMonth(5)
            else today.withDayOfMonth(5)

        val expirationDate = expiration.atStartOfDay(ZoneId.systemDefault()).toInstant()

        return createToken(claims, expirationDate)
    }

    fun createToken(claims: Map<String, Any>, expirationDate: Instant): Map<String, Any> {
        val now = Instant.now()

        // encapsula as claims personalizadas em jwtClaimsSet
        val jwtClaimsSet = JwtClaimsSet.builder()
            .issuer("kotflix")
            .subject(claims["email"].toString())
            .issuedAt(now)
            .expiresAt(expirationDate)
            .claim("customClaims", claims)
            .build()

        // gera o token assinado com a chave privada
        val jwtValue = securityConfig.jwtEncoder().encode(JwtEncoderParameters.from(jwtClaimsSet)).tokenValue

        // mapeia as informações úteis
        return mapOf(
            "token" to jwtValue,
            "issuer" to jwtClaimsSet.issuer,
            "subject" to jwtClaimsSet.subject,
            "issuedAt" to jwtClaimsSet.issuedAt,
            "expiresAt" to jwtClaimsSet.expiresAt,
            "claims" to claims
        )
    }

    fun extractAllClaims(token: String): Map<String, Any> {
        return try {
            securityConfig.jwtDecoder().decode(token).claims
        } catch (_: JwtException) {
            throw RuntimeException("Erro ao decodificar o JWT!")
        }
    }

    fun validateToken(token: String, username: String): Boolean {
        val claims = extractAllClaims(token)
        val tokenUsername = claims["sub"].toString()
        val expiration = claims["exp"] as Instant
        return (username == tokenUsername && expiration.isAfter(Instant.now()))
    }
}