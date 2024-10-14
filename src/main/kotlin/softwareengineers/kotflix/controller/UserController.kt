package softwareengineers.kotflix.controller

import jakarta.validation.Valid
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.dto.AccountDTO
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.model.entity.h2.Roles
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.service.UserService

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/user")
class UserController @Autowired constructor(
    private val service: UserService
) {

    // Receives an email and a password, creates a new user and returns its authentication token
    @Transactional
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody newAccount: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        return service.register(newAccount)
    }

    // Receives an email and a password, checks if the user exists in the database and returns its authentication token
    @PostMapping("/auth/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@Valid @RequestBody request: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        return service.login(request)
    }

    // Sends a verification code to the user's email and returns OK
    @PostMapping("/auth/send_email_code")
    @ResponseStatus(HttpStatus.OK)
    fun sendEmailCode(@Valid @RequestBody request: UserDTO.RequestEmail): ResponseEntity<UserDTO.Token> {
        return service.sendEmailCode(request.email)
    }

    // Receives a code, checks if the code is correct
    @PostMapping("/auth/confirm_code")
    @ResponseStatus(HttpStatus.OK)
    fun confirmCode(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: UserDTO.RequestCode
    ): ResponseEntity<UserDTO.Token> {
        return service.confirmCode(jwt.subject, request.code)
    }

    // Update the user's payment method
    @PostMapping("/auth/send_payment")
    @ResponseStatus(HttpStatus.OK)
    fun sendPayment(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: UserDTO.RequestPayment
    ): ResponseEntity<UserDTO.Token> {
        return service.sendPayment(jwt.subject, request.payment)
    }

    // Changes the user's password
    @PostMapping("/auth/change_password")
    @ResponseStatus(HttpStatus.OK)
    fun changePassword(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: UserDTO.RequestChangePassword
    ): ResponseEntity<UserDTO.Token> {
        return service.changePassword(jwt.subject, request.password)
    }

    @GetMapping("/settings")
    @ResponseStatus(HttpStatus.OK)
    fun getUserSettings(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<AccountDTO.Response> {
        return ResponseEntity.ok(service.getUserSettings(jwt.subject))
    }

    @GetMapping("/get_all_profiles")
    @ResponseStatus(HttpStatus.OK)
    fun getAllProfiles(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<List<ProfileDTO.Response>> {
        return ResponseEntity.ok(service.getAllProfiles(jwt.subject))
    }

    // Checks if the user is logged in as a child profile
    @GetMapping("/settings/is_child_profile_logged")
    @ResponseStatus(HttpStatus.OK)
    fun isChildProfileLogged(@AuthenticationPrincipal jwt: Jwt): ResponseEntity<Boolean> {
        return ResponseEntity.ok(service.isChildProfileLogged(jwt.subject))
    }

    // ADMIN ONLY
    @GetMapping("/get/{id}")
    fun get(@PathVariable id: Long): UserDTO.Response {
        return service.get(id)
    }

    // ADMIN ONLY
    @GetMapping("/get_by_email")
    fun getByEmail(@Valid @RequestBody request: UserDTO.RequestEmail): ResponseEntity<UserDTO.DebugResponse> {
        return service.getByEmail(request)
    }

    // ADMIN ONLY
    @GetMapping("/all")
    fun getAll(): List<UserDTO.DebugResponse> {
        return service.getAll()
    }

    // ADMIN ONLY
    @PutMapping("/update/{id}")
    fun update(@PathVariable id: Long, @RequestBody usuario: UserDTO.Request): UserDTO.Response {
        return service.update(id, usuario)
    }

    // ADMIN ONLY
    @DeleteMapping("/delete/{id}")
    fun delete(@PathVariable("id") id: Long) {
        service.delete(id)
    }
}