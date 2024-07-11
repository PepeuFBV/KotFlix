package softwareengineers.kotflix

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.http.HttpStatus
import org.junit.jupiter.api.Assertions.fail
import org.springframework.web.client.HttpStatusCodeException
import org.springframework.web.client.RestClientException
import softwareengineers.kotflix.model.CustomerDTORequest
import softwareengineers.kotflix.model.CustomerDTOResponse

@SpringBootTest(
	classes = [KotFlixApplication::class],
	webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class DTOResponseCRUDIntegrationTest(
	@Autowired var restTemplate: TestRestTemplate
) {

	var customerId: Long = 1

	@Test
	fun createCustomer() {
		val customerDTORequest = CustomerDTORequest ("John One", "Description One", false)
		val response = this.restTemplate.postForEntity("/customers/createCustomer", customerDTORequest, CustomerDTOResponse::class.java)
		customerId = response.body?.id!!
		println("Created customer with id: $customerId")
		assertTrue { response.body?.name.equals("John One") }
		assertTrue { response.body?.description.equals("Description One") }
	}

//	@Test
//	fun returnCustomerSuccessfully() {
//		createCustomer()
//		val response = this.restTemplate.getForEntity("/customers/{id}", CustomerDTOResponse::class.java, customerId)
//		assertTrue { response.body?.name.equals("John One") }
//	}

	// be careful with this test, it will create a new customer with id 2 if the test is run with any other test
//	@Test
//	fun deleteCustomerSuccessfully() {
//		createCustomer()
//		println("Deleting customer with id: $customerId")
//		this.restTemplate.delete("/customers/{id}", customerId)
//
//		// Attempt to retrieve the deleted customer
//		try {
//			this.restTemplate.getForEntity("/customers/{id}", CustomerDTOResponse::class.java, customerId)
//			// If the request does not throw an exception, fail the test
//			fail("Expected RestClientException not thrown")
//		} catch (e: RestClientException) {
//			// Assert true for parsing errors
//			assertTrue(true, "Parsing error occurred as expected")
//		}
//
//	}

//	@Test
//	fun seeAllCustomers() {
//		createCustomer()
//		createCustomer()
//		println()
//		val response = this.restTemplate.getForEntity("/customers", Array<CustomerDTOResponse>::class.java)
//		response.body?.forEach { println(it) }
//		assertTrue { response.statusCode.is2xxSuccessful }
//		assertTrue { response.body?.size!! > 0 }
//	}

//	@Test
//	fun updateCustomer() {
//		createCustomer()
//		val customerDTORequest = CustomerDTORequest ("John Two", "Description Two", false)
//		customerDTORequest.name = "John One"
//		this.restTemplate.put("/customers/{id}", customerDTORequest, customerId)
//		val response = this.restTemplate.getForEntity("/customers/{id}", CustomerDTOResponse::class.java, customerId)
//		println("Name changed from John Two to: " + response.body?.name)
//		assertTrue { response.statusCode.is2xxSuccessful }
//		assertTrue { !response.body?.done!! }
//	}

//	@Test
//	fun putCustomerSuccessfully() {
//		createCustomer()
//		val customerDTORequest = CustomerDTORequest ("John Two", "Description Two", false)
//		this.restTemplate.put("/customers/{id}", customerDTORequest, customerId)
//		val response = this.restTemplate.getForEntity("/customers/{id}", CustomerDTOResponse::class.java, customerId)
//		assertTrue { response.statusCode.is2xxSuccessful }
//		assertTrue { !response.body?.done!! }
//	}

}