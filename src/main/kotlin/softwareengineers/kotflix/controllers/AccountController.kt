package softwareengineers.kotflix.controllers

import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.AccountDTORequest
import softwareengineers.kotflix.model.AccountDTOResponse
import softwareengineers.kotflix.service.AccountService

@RestController
@RequestMapping("/accounts")
class AccountController(var accountService: AccountService) {

    @PostMapping("/createAccount")
    fun createAccount(@RequestBody newAccount: AccountDTORequest): AccountDTOResponse {
        return accountService.createAccount(newAccount)
    }

    @GetMapping("/{id}")
    fun getAccount(@PathVariable id: Long): AccountDTOResponse {
        return accountService.getAccount(id)?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found")
    }

    @GetMapping
    fun getAllAccounts(): List<AccountDTOResponse> {
        return accountService.getAllAccounts()
    }

    @DeleteMapping("/{id}")
    fun deleteAccount(@PathVariable("id") id: Long) {
        accountService.deleteAccount(id)
    }

    @PutMapping("/{id}")
    fun updateAccount(@PathVariable id: Long, @RequestBody updatedAccount: AccountDTORequest): AccountDTOResponse {
        return accountService.updateAccount(id, updatedAccount)?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found")
    }

}