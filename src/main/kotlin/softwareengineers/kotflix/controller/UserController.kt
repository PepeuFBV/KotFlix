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

    // Recebe um email e uma senha, verifica se o usuário existe e gera um token de autenticação
    @PostMapping("/auth/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@Valid @RequestBody request: UserDTO.Request): UserDTO.Token {
        return service.login(request)
    }

    // Recebe um email, verifica se o usuário existe no banco de dados e retorna seu token de autenticação
    @PostMapping("/auth/user_exists")
    @ResponseStatus(HttpStatus.OK)
    fun getUserByEmail(@Valid @RequestBody email: UserDTO.RequestEmail): UserDTO.Response {
        return service.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado")
    }

    // Recebe um email e uma senha, cria um novo usuário e retorna um token de autenticação
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody newAccount: UserDTO.Request): UserDTO.Response {
        return service.register(newAccount)
    }

    @PostMapping("/auth/confirm_code")
    @ResponseStatus(HttpStatus.OK)
    fun confirmCode(@Valid @RequestBody code: UserDTO.RequestCode): UserDTO.Token {
        return service.confirmCode(code)
    }

    // Envia um código de verificação para o email do usuário e retorna OK
    @PostMapping("/auth/send_email_code")
    @ResponseStatus(HttpStatus.OK)
    fun sendEmailCode(@Valid @RequestBody newAccount: UserDTO.RequestEmail): ResponseStatusException {
        return service.sendEmailCode(newAccount)
    }

    // Atualiza o metodo de pagamento do usuário
    @PostMapping("/auth/send_payment")
    @ResponseStatus(HttpStatus.OK)
    fun sendPayment(@Valid @RequestBody payment: UserDTO.RequestPayment): ResponseStatusException {
        return service.sendPayment(payment)
    }

    // Muda a senha do usuário
    @PostMapping("/auth/change_password")
    @ResponseStatus(HttpStatus.OK)
    fun changePassword(@Valid @RequestBody request: UserDTO.RequestChangePassword): ResponseStatusException {
        return service.changePassword(request)
    }

    // todo: remove this endpoint
    @GetMapping("/get{id}")
    fun get(@RequestParam id: Long): UserDTO.Response {
        return service.get(id)
    }

    @GetMapping("/get_by_token")
    fun getByToken(@RequestBody request: UserDTO.RequestToken): UserDTO.Response {
        return service.getByToken(request)
    }

    @GetMapping("/all")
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

}