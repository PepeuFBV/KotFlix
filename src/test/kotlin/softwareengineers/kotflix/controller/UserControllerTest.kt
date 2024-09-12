package softwareengineers.kotflix.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.test.context.ActiveProfiles
import softwareengineers.kotflix.KotFlixApplication
import softwareengineers.kotflix.model.dto.UserDTO
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assertions.fail

@SpringBootTest(
    classes = [KotFlixApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class UserControllerIntegrationTests {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    @Test
    fun `must return a token response when the registration is successful`() {

        // 1 Step: Register a new user
        val registerRequest = UserDTO.Request("newuser1@example.com", "test123!")
        val response = restTemplate.postForEntity("/user/auth/register", registerRequest, UserDTO.TokenResponse::class.java)

        assertTrue { response.statusCode.is2xxSuccessful }
        assertTrue { response.body?.token != null && response.body?.token != "" }
    }

    @Test
    fun `must return a token response and return the user data when the login is successful`() {
        val email = "newuser2@example.com"
        val password = "test123!"

        // Step 1: Create user in the system
        val userDTORegisterRequest = UserDTO.Request(email, password)
        val registerResponse = restTemplate.postForEntity("/user/auth/register", userDTORegisterRequest, UserDTO.TokenResponse::class.java)
        assertTrue { registerResponse.statusCode.is2xxSuccessful }
        assertTrue { registerResponse.body?.token != null && registerResponse.body?.token != "" }

        println("Received token in the user's creation in the login test: ${registerResponse.body}")

        // Step 2: Log in the user
        val loginRequest = UserDTO.Request(email, password)
        val loginResponse = restTemplate.postForEntity("/user/auth/login", loginRequest, UserDTO.Token::class.java)
        assertTrue { loginResponse.statusCode.is2xxSuccessful }
        val token = loginResponse.body?.token ?: fail("Could not receive response token")

        println("Login request body: ${loginResponse.body}")

        // Step 3: Check if the received token is valid in the DB
        val userRequest = UserDTO.RequestToken(token)
        println("userRequest: $userRequest")
        val validation = restTemplate.getForEntity("/user/get_by_token/$token", UserDTO.Response::class.java)

        println("Validation body: ${validation.body}")

        assertTrue { validation.statusCode.is2xxSuccessful }
        assertTrue { validation.body?.email == email }
    }
}