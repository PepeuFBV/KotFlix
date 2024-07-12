package softwareengineers.kotflix.service

import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.AccountDTORequest
import softwareengineers.kotflix.model.AccountDTOResponse
import softwareengineers.kotflix.repository.AccountEntity
import softwareengineers.kotflix.repository.AccountRepository

@Service
class AccountService(var repository: AccountRepository) {

    fun createAccount(newAccount: AccountDTORequest): AccountDTOResponse {
        val save = repository.save(
            AccountEntity(
                id = null,
                email = newAccount.email,
                creationDate = newAccount.creationDate
            )
        )
        return AccountDTOResponse(
            id = save.id!!,
            email = save.email,
            creationDate = save.creationDate
        )
    }

    fun getAccount(id: Long): AccountDTOResponse? {
        val account = repository.findById(id)
        return if (account.isPresent) {
            val accountEntity = account.get()
            AccountDTOResponse(
                id = accountEntity.id!!,
                email = accountEntity.email,
                creationDate = accountEntity.creationDate
            )
        } else {
            null
        }
    }

    fun getAllAccounts(): List<AccountDTOResponse> {
        return repository.findAll().map {
            AccountDTOResponse(
                id = it.id!!,
                email = it.email,
                creationDate = it.creationDate
            )
        }
    }

    fun deleteAccount(id: Long) {
        val account = repository.findById(id)
        if (account.isPresent) {
            repository.delete(account.get())
        } else {
            throw IllegalArgumentException("Account not found")
        }
    }

    fun updateAccount(id: Long, updatedAccount: AccountDTORequest): AccountDTOResponse? {
        val customer = repository.findById(id)
        return if (customer.isPresent) {
            val accountEntity = customer.get()
            accountEntity.email = updatedAccount.email
            accountEntity.creationDate = updatedAccount.creationDate
            val save = repository.save(accountEntity)
            AccountDTOResponse(
                id = save.id!!,
                email = save.email,
                creationDate = save.creationDate
            )
        } else {
            null
        }
    }

}