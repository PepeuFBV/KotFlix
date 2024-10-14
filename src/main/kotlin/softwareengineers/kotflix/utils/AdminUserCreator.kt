package softwareengineers.kotflix.utils

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.service.UserService

@Component
class AdminUserCreator : CommandLineRunner {

    @Autowired
    lateinit var service: UserService

    override fun run(vararg args: String?) {
        if (service.getByEmail("admin@gmail.com") == null) {
            val adminUser = User(
                email = "admin@gmail.com",
                pass = "admin123!",
                hasConfirmedEmail = true,
                hasConfirmedPayment = true,
                roles = setOf<String>("ADMIN", "USER")
            )
            service.register(adminUser)
            println("User admin created")
        } else {
            println("User admin already exists")
        }
    }
}