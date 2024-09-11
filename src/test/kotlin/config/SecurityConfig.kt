package config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.builders.WebSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { csrf -> csrf.disable() } // Desativa a proteção CSRF
            .authorizeRequests { authz ->
                authz
                    .requestMatchers("/user/**").permitAll() // Permite acesso aos endpoints de autenticação
                    .anyRequest().authenticated() // Requer autenticação para qualquer outro endpoint
            }
        return http.build()
    }
}