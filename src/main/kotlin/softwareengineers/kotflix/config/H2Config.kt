package softwareengineers.kotflix.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.orm.jpa.JpaTransactionManager
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean
import org.springframework.transaction.PlatformTransactionManager
import org.springframework.transaction.annotation.EnableTransactionManagement
import javax.sql.DataSource
import org.springframework.boot.jdbc.DataSourceBuilder

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = ["softwareengineers.kotflix.repository.h2"])
class H2Config {

    @Bean
    fun dataSource(): DataSource {
        return DataSourceBuilder
            .create()
            .driverClassName("org.h2.Driver")
            .url("jdbc:h2:file:./data/kotflix_db")
            .username("admin")
            .password("password")
            .build()
    }

    @Bean
    fun entityManagerFactory(dataSource: DataSource): LocalContainerEntityManagerFactoryBean {
        val emf = LocalContainerEntityManagerFactoryBean()
        emf.dataSource = dataSource
        emf.setPackagesToScan("softwareengineers.kotflix.model.entity.h2") // Ajuste para o pacote correto
        emf.jpaVendorAdapter = org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter()
        return emf
    }

    @Bean
    fun transactionManager(entityManagerFactory: LocalContainerEntityManagerFactoryBean): PlatformTransactionManager {
        return JpaTransactionManager(entityManagerFactory.`object` ?: throw IllegalStateException("EntityManagerFactory is null"))
    }
}