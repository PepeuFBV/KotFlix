package softwareengineers.kotflix.security

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.http.HttpMethod
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter

@Configuration
@EnableWebSecurity
class SecurityConfig @Autowired constructor(
    private val requestFilter: RequestFilter,
    private val oAuth2SuccessHandler: OAuth2SuccessHandler
) {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { csrf -> csrf.disable() }
            .sessionManagement { session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests { authorize ->
                authorize
                    .requestMatchers(HttpMethod.POST, "/user/auth/register").permitAll()
                    .requestMatchers(HttpMethod.POST, "/user/auth/login").permitAll()
                    .requestMatchers(HttpMethod.POST, "/user/auth/send_email_code").permitAll()
                    .requestMatchers(HttpMethod.GET, "/user/get_by_email").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/user/all").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/user/update/{id}").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/user/delete/{id}").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/movies/get_all").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.POST, "/movies/save_all").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/movies/delete_all").hasAuthority("ADMIN")
                    .requestMatchers(HttpMethod.GET, "/series/all").hasAuthority("ADMIN")
                    .anyRequest().authenticated()
            }
            .oauth2Login { oauth2 ->
                oauth2.successHandler(oAuth2SuccessHandler)
            }
            .oauth2ResourceServer { oauth2 ->
                oauth2.jwt { jwt ->
                    jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
                }
            }
            .addFilterBefore(requestFilter, UsernamePasswordAuthenticationFilter::class.java)

        return http.build()
    }

    private fun jwtAuthenticationConverter(): JwtAuthenticationConverter {
        val jwtAuthenticationConverter = JwtAuthenticationConverter()
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwtGrantedAuthoritiesConverter())
        return jwtAuthenticationConverter
    }

    private fun jwtGrantedAuthoritiesConverter(): Converter<Jwt, Collection<GrantedAuthority>> {
        val converter = JwtGrantedAuthoritiesConverter()
        converter.setAuthoritiesClaimName("roles")
        converter.setAuthorityPrefix("")
        return Converter { jwt ->
            val authorities = converter.convert(jwt)
            authorities
        }
    }
}