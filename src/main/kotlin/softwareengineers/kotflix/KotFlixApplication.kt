package softwareengineers.kotflix

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration
import org.springframework.boot.runApplication
import org.springframework.web.bind.annotation.CrossOrigin

@SpringBootApplication(exclude = [SecurityAutoConfiguration::class])
@CrossOrigin(origins = ["*"])
class KotFlixApplication {

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            runApplication<KotFlixApplication>(*args)
        }
    }

}