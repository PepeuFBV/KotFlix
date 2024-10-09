package softwareengineers.kotflix.utils

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import softwareengineers.kotflix.model.entity.h2.Roles
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.repository.h2.UserRepository

@Component
class AdminInitializer : CommandLineRunner {

    @Autowired
    lateinit var userRepository: UserRepository

    @Autowired
    lateinit var passwordEncoder: PasswordEncoder

    override fun run(vararg args: String?) {
        if (userRepository.findByEmail("admin@gmail.com") == null) {
            val adminUser = User(
                email = "admin@gmail.com",
                password = passwordEncoder.encode("admin123!"),
                role = Roles.Role.ADMIN.toString()
            )
            userRepository.save(adminUser)
            println("User admin created")
        } else {
            println("User admin already exists")
        }
    }
}
