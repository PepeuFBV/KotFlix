package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.dto.AccountDTO
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.model.entity.h2.Account
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.repository.h2.UserRepository
import softwareengineers.kotflix.security.JWT
import softwareengineers.kotflix.security.SecurityConfig
import softwareengineers.kotflix.utils.EmailService
import java.security.SecureRandom
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeoutException

@Service
class UserService @Autowired constructor(
    private val repository: UserRepository,
    private val accountService: AccountService,
    private val profileService: ProfileService,
    private val jwtUtil: JWT,
    private val securityConfig: SecurityConfig,
    private val emailService: EmailService
) {

    fun authenticateAndGenerateToken(user: User): ResponseEntity<UserDTO.Token> {
        val claims = mutableMapOf<String, Any>(
            "hasConfirmedEmail" to user.hasCofirmedEmail!!,
            "hasConfirmedPayment" to user.hasConfirmedPayment!!
        )

        val jwtDetails = jwtUtil.generateToken(claims).toMutableMap()
        jwtDetails["subject"] = user.email

        return ResponseEntity.ok(UserDTO.Token(
            jwtDetails["token"].toString(),
            jwtDetails["issuer"].toString(),
            jwtDetails["subject"].toString(),
            jwtDetails["issuedAt"].toString(),
            jwtDetails["expiresAt"].toString(),
            jwtDetails["claims"] as Map<String, Any>
        ))
    }

    @ExceptionHandler(ResponseStatusException::class)
    fun register(request: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        // Check if an account with the same email already exists
        val existingUser = repository.findByEmail(request.email)
        if (existingUser != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists")
        }

        // Encrypt the password
        val encryptedPassword = securityConfig.bCryptPasswordEncoder().encode(request.password)

        // Create a new user with the encrypted password
        val user = User(
            email = request.email,
            password = encryptedPassword,
            hasCofirmedEmail = false,
            hasConfirmedPayment = false,
            role = "USER"
        )

        // Save the user in the database
        val savedUser = repository.save(user)

        // Generate the current system date for account creation
        val currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))

        // Create a new account associated with the saved user
        val account = Account(
            creationDate = currentDate,
            user = savedUser
        )

        // Save the account
        val savedAccount = accountService.register(account)

        // Assign the saved account to the user
        savedUser.account = savedAccount

        // Save the updated user with the associated account
        val updatedUser = repository.save(savedUser)

        return authenticateAndGenerateToken(updatedUser)
    }

    @ExceptionHandler(BadCredentialsException::class)
    fun login(request: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        // Check if the user exists
        val user = repository.findByEmail(request.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        // Check if the password is correct
        if (!securityConfig.bCryptPasswordEncoder().matches(request.password, user.password)) {
            throw BadCredentialsException("Invalid email/password")
        }

        // If the user hasn't confirmed payment, throw an exception
//        if (!user.hasConfirmedPayment!!) {
//            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Payment method not confirmed")
//        }

        return authenticateAndGenerateToken(user)
    }

    fun sendEmailCode(user: UserDTO.RequestToken): ResponseEntity<String> {
        val email = jwtUtil.extractEmail(user.toString())
        val usr = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        val generatedCode = generateSecureCode()
        usr.tempCode = generatedCode
        usr.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(usr.email, "KotFlix - Confirmation Code",
            "Your confirmation code is $generatedCode and is valid by 15 minutes")

        repository.save(usr)

        return ResponseEntity.ok("Code sent successfully")
    }

    fun sendEmailCodeEmail(usr: UserDTO.RequestEmail): ResponseEntity<String> {
        val user = repository.findByEmail(usr.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        val generatedCode = generateSecureCode()
        user.tempCode = generatedCode
        user.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(user.email, "KotFlix - Confirmation Code",
            "Your confirmation code is $generatedCode and is valid by 15 minutes")

        repository.save(user)

        return ResponseEntity.ok("Code sent successfully")
    }

    @ExceptionHandler(ResponseStatusException::class)
    fun confirmCode(data: UserDTO.RequestCode): ResponseEntity<UserDTO.Token> {
        val email = jwtUtil.extractEmail(data.toString())
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is expired")
        }

        if (user.tempCode != data.code.toString()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is invalid")
        }

        user.hasCofirmedEmail = true
        val savedUser = repository.save(user)

        return authenticateAndGenerateToken(savedUser)
    }

    @ExceptionHandler(ResponseStatusException::class)
    fun confirmCodeEmail(data: UserDTO.RequestCodeEmail): ResponseEntity<UserDTO.Token> {
        val user = repository.findByEmail(data.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is expired")
        }

        if (user.tempCode != data.code.toString()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is invalid")
        }

        val savedUser = repository.save(user)

        return authenticateAndGenerateToken(savedUser)
    }

    fun generateSecureCode(): String {
        val random = SecureRandom()
        val code = random.nextInt(900000) + 100000
        return code.toString()
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun findByEmail(email: UserDTO.RequestEmail): ResponseEntity<User> {
        val user = repository.findByEmail(email.email) ?: throw NoSuchElementException("User does not exists")
        return ResponseEntity.ok(user)
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun sendPayment(payment: UserDTO.RequestPayment): ResponseEntity<String> {
        val email = jwtUtil.extractEmail(payment.token)
        val user = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")
        user.hasConfirmedPayment = true
        user.account!!.payment = payment.payment
        repository.save(user)
        return ResponseEntity.ok("Payment method confirmed")
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun changePassword(request: UserDTO.RequestChangePassword): ResponseEntity<String> {
        val email = jwtUtil.extractEmail(request.token)
        val user = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")
        user.password = securityConfig.bCryptPasswordEncoder().encode(request.password)
        repository.save(user)
        return ResponseEntity.ok("Password changed successfully")
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun get(id: Long): UserDTO.Response {
        val user = repository.findById(id).orElseThrow {
            NoSuchElementException("User does not exists")
        }

        val account = user.account!!
        val profilesDTO = account.profiles.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile,
                profile.logged
            )
        }
        return UserDTO.Response(
            user.id!!,
            user.email,
            AccountDTO.Response(
                account.user.id!!,
                account.creationDate,
                formatLocalDate(account.expirationDate),
                account.payment!!,
                profilesDTO
            )
        )
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun getByToken(request: UserDTO.RequestToken): ResponseEntity<UserDTO.Response> {
        val email = jwtUtil.extractEmail(request.token)
        val user = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")

        val account = user.account ?: throw NoSuchElementException("Account does not exists")
        val userId = account.user.id ?: throw NoSuchElementException("User ID does not exists")
        val payment = account.payment ?: throw NoSuchElementException("Payment is not defined")

        val profiles = account.profiles.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile,
                profile.logged
            )
        }

        return ResponseEntity.ok(UserDTO.Response(
                user.id!!,
                user.email,
                AccountDTO.Response(
                    userId,
                    account.creationDate,
                    formatLocalDate(account.expirationDate),
                    payment,
                    profiles
                )
            )
        )
    }

    // returns all users with their respective id, email and account
    fun getAll(): List<UserDTO.DebugResponse> {
        return repository.findAll().map { user ->
            UserDTO.DebugResponse(
                user.id!!,
                user.email,
                user.password,
                user.tempCode?: "", // attribute always exists
                user.codeExpiration?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))?: "", // attribute always exists
                user.hasCofirmedEmail == true, // attribute always exists
                user.hasConfirmedPayment == true, // attribute always exists
                AccountDTO.Response(
                    user.account!!.user.id!!,
                    user.account!!.creationDate,
                    formatLocalDate(user.account!!.expirationDate),
                    user.account!!.payment!!,
                    user.account!!.profiles.map { profile ->
                        ProfileDTO.Response(
                            profile.id!!,
                            profile.name,
                            profile.image,
                            profile.isChildProfile,
                            profile.logged
                        )
                    }
                )
            )
        }
    }

    // todo: remove this
    @ExceptionHandler(NoSuchElementException::class)
    fun getDataByToken(user: UserDTO.RequestToken): UserDTO.DebugResponse {
        val email = jwtUtil.extractEmail(user.token)
        val usr = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")
        return UserDTO.DebugResponse(
            usr.id!!,
            usr.email,
            usr.password,
            usr.tempCode.toString(),
            usr.codeExpiration?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))!!,
            usr.hasCofirmedEmail!!,
            usr.hasConfirmedPayment!!,
            AccountDTO.Response(
                usr.account!!.user.id!!,
                usr.account!!.creationDate,
                formatLocalDate(usr.account!!.expirationDate),
                usr.account!!.payment!!,
                usr.account!!.profiles.map { profile ->
                    ProfileDTO.Response(
                        profile.id!!,
                        profile.name,
                        profile.image,
                        profile.isChildProfile,
                        profile.logged
                    )
                }
            )
        )
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun delete(id: Long) {
        repository.findById(id).orElseThrow {
            NoSuchElementException("User does not exists")
        }
        repository.deleteById(id)
    }

    @ExceptionHandler(NoSuchElementException::class)
    fun update(id: Long, userAtt: UserDTO.Request): UserDTO.Response {
        val user = repository.findById(id).orElseThrow {
            NoSuchElementException("User does not exists")
        }

        user.email = userAtt.email
        val savedUser = repository.save(user)
        val account = savedUser.account!!
        val profilesDTO = account.profiles.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile,
                profile.logged
            )
        }
        return UserDTO.Response(
            savedUser.id!!,
            savedUser.email,
            AccountDTO.Response(
                account.user.id!!,
                account.creationDate,
                formatLocalDate(account.expirationDate),
                account.payment!!,
                profilesDTO
            )
        )
    }

    // Método que verifica se o perfil logado é de criança
    // Busca a conta através do token do usuário
    @ExceptionHandler(NoSuchElementException::class)
    fun isChildProfileLogged(request: UserDTO.RequestToken): Boolean {
        // Busca o usuário através do token
        val email = jwtUtil.extractEmail(request.token)
        val user = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")

        // Checa se o usuário tem uma conta associada
        val account = user.account ?: throw NoSuchElementException("Account does not exists")

        // Checa se o perfil logado é de criança
        return profileService.findLoggedProfile(account.id!!).isChildProfile
    }

    // Métodos apenas para formatar as datas e deixar no formato dia/mês/ano
    // ficar bonitinho no frontend!
    fun formatLocalDate(date: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        return date.format(formatter)
    }
}