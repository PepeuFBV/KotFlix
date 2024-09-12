package softwareengineers.kotflix

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.dto.UserDTO
import kotlin.test.assertTrue
import kotlin.test.fail

@ActiveProfiles("test")
@SpringBootTest(
    classes = [KotFlixApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class UserResponseTests {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    fun getUserByEmail(email: String): Boolean { // Receives a UserDTO.RequestEmail (email)
        val emailRequest = UserDTO.RequestEmail(email)
        return try {
            val response = this.restTemplate.postForEntity("/user/auth/user_exists", emailRequest, Void::class.java)
            response.statusCode.is2xxSuccessful
        } catch (err: ResponseStatusException) {
            if (err.statusCode.value() == 200) true
            else throw err
        }
    }

    @Test
    fun addUser() { // Receives a UserDTO.Request (email, password)
        val user = UserDTO.Request("test@gmail.com", password = "test123!")

        val response = this.restTemplate.postForEntity("/user/auth/register", user, UserDTO.TokenResponse::class.java)
        assertTrue { response.statusCode.is2xxSuccessful }
        assertTrue { response.body?.token != null && response.body?.token != "" }
        assertTrue { getUserByEmail(user.email) }
    }
//
//    @Test
//    fun deleteUser() { // Receives a UserDTO.Request (email, password)
//
//        // creating a user to be later removed
//        val user = UserDTO.Request("test2@gmail.com", password = "test123!")
//
//        val response = this.restTemplate.postForEntity("/user/auth/register", user, UserDTO.TokenResponse::class.java)
//        assertTrue { response.statusCode.is2xxSuccessful }
//        assertTrue { response.body?.token != null && response.body?.token != "" }
//        assertTrue { getUserByEmail(user.email) }
//
//        // removing the user
//        val userResponse = this.restTemplate.getForEntity("/user/get_by_email/${user.email}", UserDTO.Response::class.java)
//        val id = userResponse.body?.id ?: fail("User not found")
//
//        this.restTemplate.delete("/user/delete/$id")
//
//        // Verify the user is deleted
//        val userExists = getUserByEmail(user.email)
//        assertTrue { !userExists }
//    }

}