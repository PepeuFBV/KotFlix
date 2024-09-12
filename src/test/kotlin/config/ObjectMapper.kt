package config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import org.springframework.context.annotation.Bean

@Bean
fun objectMapper(): ObjectMapper {
    return jacksonObjectMapper().registerModule(KotlinModule.Builder().build())
}