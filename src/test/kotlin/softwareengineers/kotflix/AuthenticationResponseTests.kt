//package softwareengineers.kotflix
//
//import org.junit.jupiter.api.Test
//import org.springframework.beans.factory.annotation.Autowired
//import org.springframework.boot.test.context.SpringBootTest
//import org.springframework.boot.test.web.client.TestRestTemplate
//import org.springframework.http.HttpEntity
//import org.springframework.http.HttpHeaders
//import org.springframework.http.HttpMethod
//import org.springframework.test.context.ActiveProfiles
//import org.springframework.web.server.ResponseStatusException
//import softwareengineers.kotflix.model.dto.UserDTO
//import kotlin.test.assertTrue
//import kotlin.test.fail
//
//@ActiveProfiles("test") // Set the profile to test
//@SpringBootTest(
//    classes = [KotFlixApplication::class],
//    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
//)
//class AuthenticationResponseTests() {
//
//    @Autowired
//    lateinit var restTemplate: TestRestTemplate
//
//    // Is done in 3 steps
//    // 1. Register a new user and receive their token
//    // 2. Answer the email verification code, will be done here through a mock
//    // 3. Add a payment method to the user account
//    // Then check if the data is correct
//    @Test
//    fun registerUser() {
//
//        val email = "test@gmail.com"
//
//        // first step
//        val creationRequest = UserDTO.Request("newuser1@example.com", "test123!")
//        val response = restTemplate.postForEntity("/user/auth/register", creationRequest, UserDTO.TokenResponse::class.java)
//
//        println("Token recebido no teste: ${response.body}")
//
//        assertTrue { response.statusCode.is2xxSuccessful }
//        assertTrue { response.body?.token != null && response.body?.token != "" }
//
//        var token = response.body?.token!!
//
//
//        // second step
//
//        // mock to get the code sent to the email
//        var tempCode = ""
//        val tokenRequest = UserDTO.RequestToken(token)
//        try {
//            val foundUserResponse = this.restTemplate.postForEntity("/user/get_user_data_by_token", tokenRequest, UserDTO.DebugResponse::class.java)
//            tempCode = foundUserResponse.headers["tempCode"]!![0]
//            assertTrue { tempCode != "" } // check if the tempCode for the new user was found
//        } catch (err: ResponseStatusException) {
//            fail("Could not find the user to retrieve the email code")
//        }
//
//        // Actually send the code
//        val tempCodeInt = tempCode.toInt()
//        val codeRequest = UserDTO.RequestCode(token, tempCodeInt)
//        val codeResponse = this.restTemplate.postForEntity("/user/auth/confirm_code", codeRequest, UserDTO.Token::class.java)
//        assertTrue { codeResponse.statusCode.is2xxSuccessful }
//        token = codeResponse.body?.token!!
//
//
//        // third step
//        val paymentRequest = UserDTO.RequestPayment(token, "credit card")
//        try {
//            val paymentResponse = this.restTemplate.postForEntity("/user/auth/send_payment", paymentRequest, Void::class.java)
//            assertTrue { paymentResponse.statusCode.is2xxSuccessful }
//        } catch (err: ResponseStatusException) {
//            fail("Payment method could not be added to the user")
//        }
//
//
//        // check if the data is correct
//        val tokenRequest2 = UserDTO.RequestToken(token)
//        try {
//            val userFound = this.restTemplate.postForEntity(
//                "/user/get_user_data_by_token",
//                tokenRequest2,
//                UserDTO.DebugResponse::class.java
//            )
//            assertTrue { userFound.statusCode.is2xxSuccessful }
//            assertTrue { userFound.body?.email == email }
//            assertTrue { userFound.body?.hasConfirmedEmail == true }
//            assertTrue { userFound.body?.hasConfirmedPayment == true }
//        } catch (err: ResponseStatusException) {
//            fail("Could not find the user to check the data")
//        }
//
//    }
//
////    @Test
////    fun login() {
////        val email = "pedrofigueiraboaviagem@gmail.com"
////        val password = "test123!"
////
////
////        // creates user in the system
////        val userDTORegisterRequest = UserDTO.Request(email, password)
////        try {
////            val response = this.restTemplate.postForEntity("/user/auth/register", userDTORegisterRequest, UserDTO.TokenResponse::class.java)
////            assertTrue { response.statusCode.is2xxSuccessful }
////            assertTrue { response.body?.token != null && response.body?.token != "" }
////        } catch (err: ResponseStatusException) {
////            fail("Could not register the user")
////        }
////
////
////        // logs in the user
////        var token = ""
////        try {
////            val response = this.restTemplate.postForEntity("/user/auth/login", userDTORegisterRequest, UserDTO.Token::class.java)
////            assertTrue { response.statusCode.is2xxSuccessful }
////            assertTrue { response.body?.token != null && response.body?.token != "" }
////            token = response.body?.token!!
////        } catch (err: ResponseStatusException) {
////            fail("Could not login the user")
////        }
////        if (token == "") fail("Could not receive response token accordingly")
////
////
////        // check if the received token is valid in the db
////        try {
////            val userRequest = UserDTO.RequestToken(token)
////            val headers = HttpHeaders()
////            headers.set("Content-Type", "application/json")
////            val entity = HttpEntity(userRequest, headers)
////            val response = this.restTemplate.exchange(
////                "/user/get_by_token",
////                HttpMethod.POST,
////                entity,
////                UserDTO.Response::class.java
////            )
////            assertTrue { response.statusCode.is2xxSuccessful }
////            assertTrue { response.body?.email == email }
////        } catch (err: ResponseStatusException) {
////            fail("Could not retrieve user data by token")
////        }
////
////    }
//}