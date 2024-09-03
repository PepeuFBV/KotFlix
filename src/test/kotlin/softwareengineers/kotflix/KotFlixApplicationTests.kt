package softwareengineers.kotflix

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.ResponseEntity
import softwareengineers.kotflix.model.dto.UserDTO

@SpringBootTest(
	classes = [KotFlixApplication::class],
	webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class DTOResponseCRUDIntegrationTest() {

	@Autowired lateinit var restTemplate: TestRestTemplate
	var userId: Long = 1

//	@Test
//	fun registerUser() {
//		val userDTORequest = UserDTO.Request ("johndoe@gmail.com", "12345678")
//		val response = this.restTemplate.postForEntity("/api/users/register", userDTORequest, UserDTO.Response::class.java)
//		assertTrue { response.statusCode.is2xxSuccessful }
//		userId = response.body?.account?.id!!
//		println("Created user with id: $userId")
//		assertTrue { response.body?.account?.id!! > 0 }
//	}
//
//	@Test
//	fun login() {
//		val userDTORequest = UserDTO.Request("johndoe@gmail.com", "12345678")
//		val headers = HttpHeaders()
//		headers.set("Content-Type", "application/json")
//		val requestEntity = HttpEntity(userDTORequest, headers)
//		val response: ResponseEntity<UserDTO.Token> = this.restTemplate.exchange(
//			"/api/users/login",
//			HttpMethod.POST,
//			requestEntity,
//			UserDTO.Token::class.java
//		)
//		assertTrue { response.statusCode.is2xxSuccessful }
//		val token = response.body?.token!!
//		println("User token: $token")
//	}

//	@Test
//	fun returnAccountSuccessfully() {
//		createAccount()
//		val response = this.restTemplate.getForEntity("/accounts/{id}", AccountDTOResponse::class.java, accountId)
//		assertTrue { response.body?.email.equals("John One") }
//	}

	// be careful with this test, it will create a new customer with id 2 if the test is run with any other test
//	@Test
//	fun deleteAccountSuccessfully() {
//		registerUser()
//		// Attempt to retrieve the created customer
//		val response = this.restTemplate.getForEntity("/accounts/{id}", UserDTO.Response::class.java, userId)
//		assertTrue { response.statusCode.is2xxSuccessful }
//		assertTrue { response.body?.account?.id!! > 0 }
//		println("Deleting account with id: $userId")
//		this.restTemplate.delete("/accounts/{id}", userId)
//
//		// Attempt to retrieve the deleted customer
//		try {
//			this.restTemplate.getForEntity("/accounts/{id}", AccountDTOResponse::class.java, accountId)
//			// If the request does not throw an exception, fail the test
//			fail("Expected RestClientException not thrown")
//		} catch (e: RestClientException) {
//			// Assert true for parsing errors
//			assertTrue(true, "Parsing error occurred as expected")
//		}
//
//	}

//	@Test
//	fun seeAllAccounts() {
//		val response = this.restTemplate.getForEntity("/api/users", Array<UserDTO.Response>::class.java)
//		response.body?.forEach { println(it.account.id) }
//		assertTrue { response.statusCode.is2xxSuccessful }
//	    assertTrue { response.body?.isNotEmpty() == false }
//	}

//	@Test
//	fun updateAccount() {
//		createAccount()
//		val accountDTORequest = AccountDTORequest ("John Two", "today")
//		accountDTORequest.email = "John One"
//		this.restTemplate.put("/accounts/{id}", accountDTORequest, accountId)
//		val response = this.restTemplate.getForEntity("/accounts/{id}", AccountDTOResponse::class.java, accountId)
//		println("Name changed from John Two to: " + response.body?.email)
//		assertTrue { response.statusCode.is2xxSuccessful }
//		assertTrue { response.body?.email == "John One" }
//		assertTrue { response.body?.creationDate == "today" }
//	}

//	@Test
//	fun putAccountSuccessfully() {
//		createAccount()
//		val accountDTORequest = AccountDTORequest ("John Two", "today")
//		this.restTemplate.put("/accounts/{id}", accountDTORequest, accountId)
//		val response = this.restTemplate.getForEntity("/accounts/{id}", AccountDTOResponse::class.java, accountId)
//		assertTrue { response.statusCode.is2xxSuccessful }
//		assertTrue { response.body?.email == "John Two" }
//		assertTrue { response.body?.creationDate == "today" }
//	}

}