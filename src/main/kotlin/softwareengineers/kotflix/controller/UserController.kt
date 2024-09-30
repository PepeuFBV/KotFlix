package softwareengineers.kotflix.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.service.UserService

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/user")
class UserController @Autowired constructor(private val service: UserService) {

    // Receives an email and a password, checks if the user exists in the database and returns its authentication token
    @PostMapping("/auth/login")
    @ResponseStatus(HttpStatus.OK)
    fun login(@Valid @RequestBody request: UserDTO.Request): UserDTO.Token {
        return service.login(request)
    }

    @PostMapping("/get_all_profiles")
    @ResponseStatus(HttpStatus.OK)
    fun getAllProfiles(@Valid @RequestBody request: UserDTO.RequestToken): List<UserDTO.ProfileResponse> {
        return service.getAllProfiles(request)
    }

    @PostMapping("/get_profile")
    @ResponseStatus(HttpStatus.OK)
    fun getProfile(@Valid @RequestBody request: UserDTO.RequestProfile): UserDTO.ProfileFullResponse {
        return service.getProfile(request)
    }

    @PostMapping("/get_settings_by_token")
    @ResponseStatus(HttpStatus.OK)
    fun getSettingsByToken(@Valid @RequestBody request: UserDTO.RequestSettings): UserDTO.SettingsResponse {
        return service.getSettingsByToken(request)
    }

    // Receives an email, checks if the user exists in the database and returns status
    @PostMapping("/auth/user_exists")
    @ResponseStatus(HttpStatus.OK)
    fun getUserByEmail(@Valid @RequestBody email: UserDTO.RequestEmail): ResponseStatusException {
        return service.findByEmail(email)
    }

    // Receives an email and a password, creates a new user and returns its authentication token
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody newAccount: UserDTO.Request): UserDTO.TokenResponse {
        return service.register(newAccount)
    }

    // Receives an token and a code, checks if the code is correct and returns a new authentication token generated for the user
    @PostMapping("/auth/confirm_code")
    @ResponseStatus(HttpStatus.OK)
    fun confirmCode(@Valid @RequestBody code: UserDTO.RequestCode): UserDTO.Token {
        return service.confirmCode(code)
    }

    // Receives an email and a code, checks if the code is correct and returns a new authentication token generated for the user
    @PostMapping("/auth/confirm_code_email")
    @ResponseStatus(HttpStatus.OK)
    fun confirmCodeEmail(@Valid @RequestBody code: UserDTO.RequestCodeEmail): UserDTO.TokenResponse {
        return service.confirmCodeEmail(code)
    }

    // Sends a verification code to the user's email and returns OK
    @PostMapping("/auth/send_email_code")
    @ResponseStatus(HttpStatus.OK)
    fun sendEmailCode(@Valid @RequestBody newAccount: UserDTO.RequestToken): ResponseStatusException {
        return service.sendEmailCode(newAccount)
    }

    // Sends a verification code to the user's email and returns OK, but only the email is required on the request
    @PostMapping("/auth/send_email_code_email")
    @ResponseStatus(HttpStatus.OK)
    fun sendEmailCodeEmail(@Valid @RequestBody email: UserDTO.RequestEmail): ResponseStatusException {
        return service.sendEmailCodeEmail(email)
    }

    // Update the user's payment method
    @PostMapping("/auth/send_payment")
    @ResponseStatus(HttpStatus.OK)
    fun sendPayment(@Valid @RequestBody payment: UserDTO.RequestPayment): ResponseStatusException {
        return service.sendPayment(payment)
    }

    // Changes the user's password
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

    // Alternative method
    // Receives a token and returns the user's information
//    @GetMapping("/get_by_token")
//    fun getByToken(@RequestParam token: String): UserDTO.Response {
//        return service.getByToken(UserDTO.RequestToken(token))
//    }

    @GetMapping("/get_by_token/{token}")
    fun getByToken(@PathVariable token: String): UserDTO.Response {
        return service.getByToken(UserDTO.RequestToken(token))
    }


    // todo: remove this endpoint
    @GetMapping("/all")
    fun getAll(): List<UserDTO.DebugResponse> {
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

    // todo: remove this endpoint
    @PostMapping("/get_user_data_by_token")
    @ResponseStatus(HttpStatus.OK)
    fun getDataByToken(@RequestBody request: UserDTO.RequestToken): UserDTO.DebugResponse {
        return service.getDataByToken(request)
    }

}