package softwareengineers.kotflix.service

import org.apache.catalina.util.CustomObjectInputStream
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.CustomerDTORequest
import softwareengineers.kotflix.model.CustomerDTOResponse
import softwareengineers.kotflix.repository.CustomerEntity
import softwareengineers.kotflix.repository.CustomerRepository

@Service
class CustomerService(var repository: CustomerRepository) {

    fun createCustomer(newCustomer: CustomerDTORequest): CustomerDTOResponse {
        val save = repository.save(
            CustomerEntity(
                id = null,
                name = newCustomer.name,
                description = newCustomer.description,
                done = newCustomer.done
            )
        )
        return CustomerDTOResponse(
            id = save.id!!,
            name = save.name,
            description = save.description,
            done = save.done
        )
    }

    fun getCustomer(id: Long): CustomerDTOResponse? {
        val customer = repository.findById(id)
        return if (customer.isPresent) {
            val customerEntity = customer.get()
            CustomerDTOResponse(
                id = customerEntity.id!!,
                name = customerEntity.name,
                description = customerEntity.description,
                done = customerEntity.done
            )
        } else {
            null
        }
    }

    fun getAllCustomers(): List<CustomerDTOResponse> {
        return repository.findAll().map {
            CustomerDTOResponse(
                id = it.id!!,
                name = it.name,
                description = it.description,
                done = it.done
            )
        }
    }

    fun deleteCustomer(id: Long) {
        val customer = repository.findById(id)
        if (customer.isPresent) {
            repository.delete(customer.get())
        } else {
            throw IllegalArgumentException("Customer not found")
        }
    }

    fun updateCustomer(id: Long, updatedCustomer: CustomerDTORequest): CustomerDTOResponse? {
        val customer = repository.findById(id)
        return if (customer.isPresent) {
            val customerEntity = customer.get()
            customerEntity.name = updatedCustomer.name
            customerEntity.description = updatedCustomer.description
            customerEntity.done = updatedCustomer.done
            val save = repository.save(customerEntity)
            CustomerDTOResponse(
                id = save.id!!,
                name = save.name,
                description = save.description,
                done = save.done
            )
        } else {
            null
        }
    }

}