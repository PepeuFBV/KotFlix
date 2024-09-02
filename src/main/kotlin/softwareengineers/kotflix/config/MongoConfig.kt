package softwareengineers.kotflix.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.beans.factory.annotation.Value
import org.springframework.data.mongodb.core.MongoTemplate
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients

@Configuration
class MongoConfig {

    @Value("\${spring.data.mongodb.uri:mongodb://localhost:27017/MetaDados}")
    private lateinit var mongoUri: String

    @Value("\${spring.data.mongodb.database:MetaDados}")
    private lateinit var databaseName: String

    @Bean
    fun mongoClient(): MongoClient {
        return MongoClients.create(mongoUri)
    }

    @Bean
    fun mongoTemplate(): MongoTemplate {
        return MongoTemplate(mongoClient(), databaseName)
    }
}