package softwareengineers.kotflix.security

import com.nimbusds.jose.jwk.*
import com.nimbusds.jose.jwk.source.ImmutableJWKSet
import com.nimbusds.jose.proc.SecurityContext
import io.jsonwebtoken.*
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import org.springframework.stereotype.Component
import softwareengineers.kotflix.model.entity.h2.User
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Component
class JWT {

    @Value("\${jwt.public.key}")
    private lateinit var publicKey: RSAPublicKey

    @Value("\${jwt.private.key}")
    private lateinit var privateKey: RSAPrivateKey

    fun generateToken(user: User, claims: Map<String, Any>): Map<String, Any> {
        val today = LocalDate.now()

        // define a data de expiração para o dia 5 do mês seguinte
        val expiration =
            if (today.dayOfMonth > 5) today.plusMonths(1).withDayOfMonth(5)
            else today.withDayOfMonth(5)

        val expirationDate = expiration.atStartOfDay(ZoneId.systemDefault()).toInstant()

        return createToken(user, claims, expirationDate)
    }

    fun createToken(user: User, claims: Map<String, Any>, expirationDate: Instant): Map<String, Any> {
        val roles = user.getAuthorities().map { it.authority }

        // encapsula as claims personalizadas em jwtClaimsSet
        val jwtClaimsSet = JwtClaimsSet.builder()
            .issuer("http://localhost:8080/")
            .subject(user.email)
            .issuedAt(Instant.now())
            .expiresAt(expirationDate)
            .claim("roles", roles)
            .claim("customClaims", claims)
            .build()

        // gera o token assinado com a chave privada
        val jwtValue = jwtEncoder().encode(JwtEncoderParameters.from(jwtClaimsSet))

        // mapeia as informações úteis
        return mapOf(
            "token" to jwtValue.tokenValue,
            "issuer" to jwtValue.issuer,
            "subject" to jwtClaimsSet.subject,
            "issuedAt" to jwtClaimsSet.issuedAt,
            "expiresAt" to jwtClaimsSet.expiresAt,
            "roles" to roles,
            "claims" to claims
        )
    }

    fun extractAllClaims(response: HttpServletResponse, token: String): Map<String, Any> {
        return try {
            jwtDecoder().decode(token).claims
        } catch (_: ExpiredJwtException) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token expirado!")
            throw RuntimeException("Token expirado!")
        } catch (_: MalformedJwtException) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Token malformado!")
            throw RuntimeException("Token malformado!")
        } catch (_: UnsupportedJwtException) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Token não suportado!")
            throw RuntimeException("Token não suportado!")
        } catch (_: SignatureException) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Assinatura do token inválida!")
            throw RuntimeException("Assinatura do token inválida!")
        } catch (_: JwtException) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Erro ao decodificar o JWT!")
            throw RuntimeException("Erro ao decodificar o JWT!")
        }
    }

    fun validateToken(response: HttpServletResponse, token: String, username: String): Boolean {
        val claims = extractAllClaims(response, token)
        val tokenUsername = claims["sub"].toString()
        val expiration = claims["exp"] as Instant
        return (username == tokenUsername && expiration.isAfter(Instant.now()))
    }

    @Bean
    fun jwtDecoder(): JwtDecoder {
        return NimbusJwtDecoder.withPublicKey(publicKey).build()
    }

    @Bean
    fun jwtEncoder(): JwtEncoder {
        val jwk = RSAKey.Builder(this.publicKey).privateKey(privateKey).build()
        val jwks = ImmutableJWKSet<SecurityContext>(JWKSet(jwk))
        return NimbusJwtEncoder(jwks)
    }
}