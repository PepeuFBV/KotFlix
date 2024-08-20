package softwareengineers.kotflix.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.service.UserService

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/api")
class UserController @Autowired constructor(private val service: UserService) {

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): UserDTO.Response {
        return service.get(id)
    }

    @GetMapping("/users/user_exists")
    @ResponseStatus(HttpStatus.OK)
    fun getUserByEmail(@RequestParam email: String): UserDTO.Response? {
        return service.findByEmail(UserDTO.ExistsRequest(email)) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
    }

    @PostMapping("/auth/send_email_code")
    @ResponseStatus(HttpStatus.OK)
    fun sendEmailCode(@Valid @RequestBody newAccount: UserDTO.Request): ResponseStatusException {
        return service.sendEmailCode(newAccount)
    }

    @PostMapping("/auth/send_email_code_recovery")
    @ResponseStatus(HttpStatus.OK)
    fun sendEmailCodeRecovery(@Valid @RequestBody newAccount: UserDTO.ExistsRequest): ResponseStatusException {
        return service.sendEmailCodeRecovery(newAccount)
    }

    @GetMapping("/auth/confirm_code")
    @ResponseStatus(HttpStatus.OK)
    fun confirmCode(@Valid @RequestBody newAccount: UserDTO.RequestCode): UserDTO.Token {
        return service.confirmCode(newAccount)
    }

    @PostMapping("/users/register")
    @ResponseStatus(HttpStatus.OK)
    fun register(@Valid @RequestBody newAccount: UserDTO.Request): UserDTO.Response {
        return service.register(newAccount)
    }

    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    fun getAll(): List<UserDTO.Response> {
        return service.getAll()
    }

    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun delete(@PathVariable("id") id: Long) {
        service.delete(id)
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun update(@PathVariable id: Long, @RequestBody usuario: UserDTO.Request): UserDTO.Response {
        return service.update(id, usuario)
    }

    @PostMapping("/users/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@Valid @RequestBody request: UserDTO.Request): UserDTO.Token {
        return service.login(request)
    }

}