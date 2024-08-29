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
@RequestMapping("/user")
class UserController @Autowired constructor(private val service: UserService) {

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody newAccount: UserDTO.Request): UserDTO.Response {
        return service.register(newAccount)
    }

    @PostMapping("/auth/user_exists")
    @ResponseStatus(HttpStatus.OK)
    fun getUserByEmail(@Valid @RequestBody email: UserDTO.RequestEmail): UserDTO.Response {
        return service.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
    }

    @PostMapping("/auth/send_email_code")
    @ResponseStatus(HttpStatus.OK)
    fun sendEmailCode(@Valid @RequestBody newAccount: UserDTO.RequestCode): UserDTO.ResponseCode {
        return service.sendEmailCode(newAccount)
    }

    @GetMapping("/{id}")
    fun get(@PathVariable id: Long): UserDTO.Response {
        return service.get(id)
    }

    @GetMapping
    fun getAll(): List<UserDTO.Response> {
        return service.getAll()
    }

    // todo: remove this endpoint
    @DeleteMapping("/{id}")
    fun delete(@PathVariable("id") id: Long) {
        service.delete(id)
    }

    // todo: remove this endpoint
    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @RequestBody usuario: UserDTO.Request): UserDTO.Response {
        return service.update(id, usuario)
    }

    @PostMapping("/auth/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@Valid @RequestBody request: UserDTO.Request): UserDTO.Response {
        return service.login(request)
    }

}