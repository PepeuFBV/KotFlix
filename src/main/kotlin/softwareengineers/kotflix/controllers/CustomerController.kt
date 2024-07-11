package softwareengineers.kotflix.controllers

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.CustomerDTORequest
import softwareengineers.kotflix.model.CustomerDTOResponse
import softwareengineers.kotflix.service.CustomerService

@RestController
@RequestMapping("/customers")
class CustomerController(var customerService: CustomerService) {

    @PostMapping("/createCustomer")
    fun createCustomer(@RequestBody newCustomer: CustomerDTORequest): CustomerDTOResponse {
        return customerService.createCustomer(newCustomer)
    }

    @GetMapping("/{id}")
    fun getCustomer(@PathVariable id: Long): CustomerDTOResponse {
        return customerService.getCustomer(id)?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found")
    }

    @GetMapping
    fun getAllCustomers(): List<CustomerDTOResponse> {
        return customerService.getAllCustomers()
    }

    @DeleteMapping("/{id}")
    fun deleteCustomer(@PathVariable("id") id: Long) {
        customerService.deleteCustomer(id)
    }

    @PutMapping("/{id}")
    fun updateCustomer(@PathVariable id: Long, @RequestBody updatedCustomer: CustomerDTORequest): CustomerDTOResponse {
        return customerService.updateCustomer(id, updatedCustomer)?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found")
    }

}