package softwareengineers.kotflix

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.test.context.ActiveProfiles
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import softwareengineers.kotflix.model.dto.UserDTO

@ActiveProfiles("test")
@SpringBootTest(
	classes = [KotFlixApplication::class],
	webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class KotFlixApplicationTests() {

	@Autowired lateinit var restTemplate: TestRestTemplate



}