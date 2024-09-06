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

@ActiveProfiles("test") // Set the profile to test
@SpringBootTest(
    classes = [KotFlixApplication::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class AuthenticationResponseTests() {

    @Autowired
    lateinit var restTemplate: TestRestTemplate

    // Is done in 3 steps
    // 1. Register a new user and receive their token
    // 2. Answer the email verification code, will be done here through a mock
    // 3. Add a payment method to the user account
    // Then check if the data is correct
    @Test
    fun registerUser() {

        val email = "test@gmail.com"

        // first step
        val creationRequest = UserDTO.Request (email, "test123!")
        val response = this.restTemplate.postForEntity("/user/auth/register", creationRequest, UserDTO.TokenResponse::class.java)
        assertTrue { response.statusCode.is2xxSuccessful }
        assertTrue { response.body?.token != null && response.body?.token != "" }
        var token = response.body?.token!!


        // second step

        // mock to get the code sent to the email
        var tempCode = ""
        token = "123456"
        val tokenRequest = UserDTO.RequestToken(token)
        try {
            val foundUserResponse = this.restTemplate.postForEntity("/user/get_user_data_by_token", tokenRequest, UserDTO.DebugResponse::class.java)
            print(foundUserResponse)
            tempCode = foundUserResponse.headers["tempCode"]!![0]
            assertTrue { tempCode != "" } // check if the tempCode for the new user was found
        } catch (err: ResponseStatusException) {
            fail("Could not find the user to retrieve the email code")
        }

        // Actually send the code
        val tempCodeInt = tempCode.toInt()
        val codeRequest = UserDTO.RequestCode(token, tempCodeInt)
        val codeResponse = this.restTemplate.postForEntity("/user/auth/confirm_code", codeRequest, UserDTO.Token::class.java)
        assertTrue { codeResponse.statusCode.is2xxSuccessful }
        token = codeResponse.body?.token!!


        // third step
        val paymentRequest = UserDTO.RequestPayment(token, "credit card")
        try {
            val paymentResponse = this.restTemplate.postForEntity("/user/auth/send_payment", paymentRequest, Void::class.java)
            assertTrue { paymentResponse.statusCode.is2xxSuccessful }
        } catch (err: ResponseStatusException) {
            fail("Payment method could not be added to the user")
        }


        // check if the data is correct
        val tokenRequest2 = UserDTO.RequestToken(token)
        try {
            val userFound = this.restTemplate.postForEntity(
                "/user/get_user_data_by_token",
                tokenRequest2,
                UserDTO.DebugResponse::class.java
            )
            assertTrue { userFound.statusCode.is2xxSuccessful }
            assertTrue { userFound.body?.email == email }
            assertTrue { userFound.body?.hasConfirmedEmail == true }
            assertTrue { userFound.body?.hasConfirmedPayment == true }
        } catch (err: ResponseStatusException) {
            fail("Could not find the user to check the data")
        }

    }

//    @Test
//    fun login() {
//        val userDTORequest = UserDTO.Request("johndoe@gmail.com", "12345678")
//        val headers = HttpHeaders()
//        headers.set("Content-Type", "application/json")
//        val requestEntity = HttpEntity(userDTORequest, headers)
//        val response: ResponseEntity<UserDTO.Token> = this.restTemplate.exchange(
//            "/api/users/login",
//            HttpMethod.POST,
//            requestEntity,
//            UserDTO.Token::class.java
//        )
//        assertTrue { response.statusCode.is2xxSuccessful }
//        val token = response.body?.token!!
//        println("User token: $token")
//    }

}