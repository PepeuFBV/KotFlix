package softwareengineers.kotflix.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.AccountDTO
import softwareengineers.kotflix.service.AccountService
import org.springframework.beans.factory.annotation.Autowired
import java.lang.IllegalArgumentException
import java.util.NoSuchElementException

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/api/accounts")
class AccountController @Autowired constructor(
    private val accountService: AccountService
) {
    // Um código de respeito!

    // Cria uma nova conta (Se for usar né...)
    @PostMapping
    fun createAccount(@Valid @RequestBody request: AccountDTO.CreateRequest): ResponseEntity<AccountDTO.Response> {
        return try {
            val accountResponse = accountService.saveAccount(request)
            ResponseEntity.status(HttpStatus.CREATED).body(accountResponse)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    // Atualiza uma conta existente
    @PutMapping("/{id}")
    fun updateAccount(
        @PathVariable id: Long,
        @Valid @RequestBody request: AccountDTO.Request
    ): ResponseEntity<AccountDTO.Response> {
        return try {
            val accountResponse = accountService.updateAccount(id, request)
            ResponseEntity.ok(accountResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se a conta não for encontrada
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    // Deleta uma conta por ID
    @DeleteMapping("/{id}")
    fun deleteAccount(@PathVariable id: Long): ResponseEntity<Void> {
        return try {
            accountService.deleteAccountById(id)
            ResponseEntity.noContent().build() // Retorna 204 No Content após a exclusão
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build() // Retorna erro 404 se a conta não for encontrada
        }
    }

    // Obtém uma conta por ID
    @GetMapping("/{id}")
    fun findAccountById(@PathVariable id: Long): ResponseEntity<AccountDTO.Response> {
        return try {
            val accountResponse = accountService.findAccountById(id)
            ResponseEntity.ok(accountResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se a conta não for encontrada
        }
    }
}