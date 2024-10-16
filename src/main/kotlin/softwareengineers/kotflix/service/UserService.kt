package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Bean
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.dto.AccountDTO
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.model.entity.h2.Account
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.repository.h2.UserRepository
import softwareengineers.kotflix.security.JWT
import softwareengineers.kotflix.utils.EmailService
import java.security.SecureRandom
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class UserService @Autowired constructor(
    private val repository: UserRepository,
    private val accountService: AccountService,
    private val profileService: ProfileService,
    private val jwtUtil: JWT,
    private val emailService: EmailService
) : UserDetailsService {

    // implementação da interface UserDetailsService
    override fun loadUserByUsername(email: String): User {
        return repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")
    }

    fun authenticateAndGenerateToken(user: User): ResponseEntity<UserDTO.Token> {
        val claims = mutableMapOf<String, Any>(
            "hasConfirmedEmail" to user.hasConfirmedEmail!!,
            "hasConfirmedPayment" to user.hasConfirmedPayment!!
        )

        val jwtDetails = jwtUtil.generateToken(user, claims).toMutableMap()

        return ResponseEntity.ok(UserDTO.Token(
            jwtDetails["token"].toString(),
            jwtDetails["issuer"].toString(),
            jwtDetails["subject"].toString(),
            jwtDetails["issuedAt"].toString(),
            jwtDetails["expiresAt"].toString(),
            jwtDetails["claims"] as Map<String, Any>
        ))
    }

    fun register(request: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        // Check if an account with the same email already exists
        val existingUser = repository.findByEmail(request.email)
        if (existingUser != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists")
        }

        // Encrypt the password
        val encryptedPassword = bCryptPasswordEncoder().encode(request.password)

        // Create a new user with the encrypted password
        val user = User(
            email = request.email,
            pass = encryptedPassword,
            hasConfirmedEmail = false,
            hasConfirmedPayment = false,
            roles = setOf<String>("USER")
        )

        // Generate the current system date for account creation
        val currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))

        // Create a new account associated with the user
        user.account = Account(
            creationDate = currentDate,
            user = user
        )

        return authenticateAndGenerateToken(repository.save(user))
    }

    fun register(user: User) {
        val encryptedPassword = bCryptPasswordEncoder().encode(user.pass)
        user.pass = encryptedPassword
        val currentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))
        val account = Account(
            creationDate = currentDate,
            user = user
        )
        user.account = account
        repository.save(user)
    }

    fun login(request: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        // Check if the user exists
        val user = repository.findByEmail(request.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        // Check if the password is correct
        if (!bCryptPasswordEncoder().matches(request.password, user.password)) {
            throw BadCredentialsException("Invalid email/password")
        }

        // If the user hasn't confirmed email, throw an exception
        if (!user.hasConfirmedEmail!!) throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email not confirmed")

        // If the user hasn't confirmed payment, throw an exception
        if (!user.hasConfirmedPayment!!) throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Payment method not confirmed")

        return authenticateAndGenerateToken(user)
    }

    fun sendConfirmationCode(email: String): ResponseEntity<String> {
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exist")

        val generatedCode = generateSecureCode()
        user.tempCode = generatedCode
        user.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(user.email, "KotFlix - Confirmation Code",
            "Your confirmation code is $generatedCode and is valid for 15 minutes")

        repository.save(user)

        return ResponseEntity.ok("Code sent successfully to email ${user.email}")
    }

    fun sendRecoveryCode(email: String): ResponseEntity<String> {
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exist")

        val generatedCode = generateSecureCode()
        user.tempCode = generatedCode
        user.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(user.email, "KotFlix - Recovery Password Code",
            "Your recovery passowrd code is $generatedCode and is valid for 15 minutes")

        repository.save(user)

        return ResponseEntity.ok("Code sent successfully")
    }

    fun confirmCode(email: String, code: String): ResponseEntity<UserDTO.Token> {
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is expired")
        }

        if (user.tempCode != code) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is invalid")
        }

        user.hasConfirmedEmail = true

        return authenticateAndGenerateToken(repository.save(user))
    }

    fun confirmCode(request: UserDTO.RequestEmailCode): ResponseEntity<UserDTO.Token> {
        val user = repository.findByEmail(request.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User does not exists")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is expired")
        }

        if (user.tempCode != request.code) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Confirmation code is invalid")
        }

        return authenticateAndGenerateToken(repository.save(user))
    }

    fun sendPayment(email: String, payment: String): ResponseEntity<UserDTO.Token> {
        val user = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")
        user.hasConfirmedPayment = true
        user.account!!.payment = payment
        return authenticateAndGenerateToken(repository.save(user))
    }

    fun changePassword(email: String, password: String): ResponseEntity<UserDTO.Token> {
        val user = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")
        user.pass = bCryptPasswordEncoder().encode(password)
        return authenticateAndGenerateToken(repository.save(user))
    }

    private fun generateSecureCode(): String {
        val secureRandom = SecureRandom()
        val code = secureRandom.nextInt(999999)
        return String.format("%06d", code)
    }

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

    fun getByEmail(request: UserDTO.RequestEmail): ResponseEntity<UserDTO.DebugResponse> {
        val user = repository.findByEmail(request.email) ?: throw NoSuchElementException("User does not exists")

        val account = user.account ?: throw NoSuchElementException("Account does not exists")
        val userId = account.user.id ?: throw NoSuchElementException("User ID does not exists")
        account.payment ?: throw NoSuchElementException("Payment is not defined")

        val profiles = account.profiles.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile,
                profile.logged
            )
        }

        return ResponseEntity.ok(
            UserDTO.DebugResponse(
                userId,
                user.email,
                user.pass,
                user.tempCode ?: "",
                user.codeExpiration?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) ?: "",
                user.hasConfirmedEmail == true,
                user.hasConfirmedPayment == true,
                AccountDTO.Response(
                    account.user.id!!,
                    account.creationDate,
                    formatLocalDate(account.expirationDate),
                    account.payment!!,
                    profiles
                )
            )
        )
    }

    fun getByEmail(email: String): User? {
        return repository.findByEmail(email)
    }

    fun getUserSettings(email: String): AccountDTO.Response {
        val user = loadUserByUsername(email)
        val account = user.account ?: throw IllegalStateException()
        return accountService.toAccountResponseDTO(account)
    }

    fun getAllProfiles(email: String): List<ProfileDTO.Response> {
        val accountDto = getUserSettings(email)
        return accountDto.profiles
    }

    // returns all users with their respective id, email and account
    fun getAll(): List<UserDTO.DebugResponse> {
        return repository.findAll().map { user ->
            UserDTO.DebugResponse(
                user.id!!,
                user.email,
                user.pass,
                user.tempCode ?: "",
                user.codeExpiration?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) ?: "",
                user.hasConfirmedEmail == true,
                user.hasConfirmedPayment == true,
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

    fun delete(id: Long) {
        repository.findById(id).orElseThrow {
            NoSuchElementException("User does not exists")
        }
        repository.deleteById(id)
    }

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
    fun isChildProfileLogged(email: String): Boolean {
        // Busca o usuário através do token
        val user = repository.findByEmail(email) ?: throw NoSuchElementException("User does not exists")

        // Checa se o usuário tem uma conta associada
        val account = user.account ?: throw NoSuchElementException("Account does not exists")

        // Checa se o perfil logado é de criança
        return profileService.findLoggedProfile(account.id!!).isChildProfile
    }

    // todo: remover sobrecarga e modificar controller e service de movie
    fun isChildProfileLogged(token: UserDTO.RequestToken): Boolean {
        return true
    }

    // Métodos apenas para formatar as datas e deixar no formato dia/mês/ano
    // ficar bonitinho no frontend!
    fun formatLocalDate(date: LocalDate): String {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        return date.format(formatter)
    }

    @Bean
    fun bCryptPasswordEncoder(): BCryptPasswordEncoder {
        return BCryptPasswordEncoder()
    }

    fun jwtUtil(): JWT {
        return jwtUtil
    }
}