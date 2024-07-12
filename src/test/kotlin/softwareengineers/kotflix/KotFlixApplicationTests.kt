package softwareengineers.kotflix

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.web.client.RestClientException
import softwareengineers.kotflix.model.AccountDTORequest
import softwareengineers.kotflix.model.AccountDTOResponse
import kotlin.test.junit5.JUnit5Asserter.fail

@SpringBootTest(
	classes = [KotFlixApplication::class],
	webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class DTOResponseCRUDIntegrationTest(
	@Autowired var restTemplate: TestRestTemplate
) {

	var accountId: Long = 1

	@Test
	fun createAccount() {
		val accountDTORequest = AccountDTORequest ("John One", "today")
		val response = this.restTemplate.postForEntity("/accounts/createAccount", accountDTORequest, AccountDTOResponse::class.java)
		accountId = response.body?.id!!
		println("Created account with id: $accountId")
		assertTrue { response.body?.email.equals("John One") }
		assertTrue { response.body?.creationDate.equals("today") }
	}

//	@Test
//	fun returnAccountSuccessfully() {
//		createAccount()
//		val response = this.restTemplate.getForEntity("/accounts/{id}", AccountDTOResponse::class.java, accountId)
//		assertTrue { response.body?.email.equals("John One") }
//	}

	// be careful with this test, it will create a new customer with id 2 if the test is run with any other test
//	@Test
//	fun deleteAccountSuccessfully() {
//		createAccount()
//		println("Deleting account with id: $accountId")
//		this.restTemplate.delete("/accounts/{id}", accountId)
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
//		createAccount()
//		createAccount()
//		println()
//		val response = this.restTemplate.getForEntity("/accounts", Array<AccountDTOResponse>::class.java)
//		response.body?.forEach { println(it) }
//		assertTrue { response.statusCode.is2xxSuccessful }
//		assertTrue { response.body?.size!! > 0 }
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