package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.stereotype.Service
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
            "email" to user.email,
            "hasConfirmedEmail" to user.hasCofirmedEmail!!,
            "hasConfirmedPayment" to user.hasConfirmedPayment!!
        )

        val jwtDetails = jwtUtil.generateToken(claims)

        return ResponseEntity.ok(UserDTO.Token(
            jwtDetails["token"].toString(),
            jwtDetails["issuer"].toString(),
            jwtDetails["subject"].toString(),
            jwtDetails["issuedAt"].toString(),
            jwtDetails["expiresAt"].toString(),
            jwtDetails["claims"]as Map<String, Any> // todo: serializar o mapa de claims
        ))
    }

    fun register(request: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        // Check if an account with the same email already exists
        val existingUser = repository.findByEmail(request.email)
        if (existingUser != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta cadastrada com este email")
        }

        // Encrypt the password
        val encryptedPassword = securityConfig.bCryptPasswordEncoder().encode(request.password)

        // Create a new user with the encrypted password
        val user = User(
            email = request.email,
            password = encryptedPassword,
            hasCofirmedEmail = false,
            hasConfirmedPayment = false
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

        // Map profiles to DTOs
//        val profilesDTO = savedAccount.profiles.map { profile ->
//            ProfileDTO.Response(
//                profile.id!!,
//                profile.name,
//                profile.image,
//                profile.isChildProfile,
//                profile.logged
//            )
//        }

        return authenticateAndGenerateToken(updatedUser)
    }

    fun login(request: UserDTO.Request): ResponseEntity<UserDTO.Token> {
        // Check if the user exists
        val user = repository.findByEmail(request.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        // If the user hasn't confirmed payment, throw an exception
        if (!securityConfig.bCryptPasswordEncoder().matches(request.password, user.password)) {
            throw BadCredentialsException("Email/Senha incorretos")
        }

        return authenticateAndGenerateToken(user)
    }

    fun sendEmailCode(user: UserDTO.RequestToken): ResponseEntity<String> {
        val email = jwtUtil.extractEmail(user.toString())
        val usr = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val generatedCode = generateSecureCode()
        usr.tempCode = generatedCode
        usr.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(usr.email, "KotFlix - Código de Confirmação",
            "Seu código de confirmação é $generatedCode e é válido por 15 minutos")

        repository.save(usr)

        return ResponseEntity.ok("Código enviado com sucesso")
    }

    fun sendEmailCodeEmail(usr: UserDTO.RequestEmail): ResponseEntity<String> {
        val user = repository.findByEmail(usr.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val generatedCode = generateSecureCode()
        user.tempCode = generatedCode
        user.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(user.email, "KotFlix - Código de Confirmação",
            "Seu código de confirmação é $generatedCode e é válido por 15 minutos")

        repository.save(user)

        return ResponseEntity.ok("Código enviado com sucesso")
    }

    fun confirmCode(data: UserDTO.RequestCode): ResponseEntity<UserDTO.Token> {
        val email = jwtUtil.extractEmail(data.toString())
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação expirado")
        }

        if (user.tempCode != data.code.toString()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação inválido")
        }

        user.hasCofirmedEmail = true
        val savedUser = repository.save(user)

        return authenticateAndGenerateToken(savedUser)
    }

    fun confirmCodeEmail(data: UserDTO.RequestCodeEmail): ResponseEntity<UserDTO.Token> {
        val user = repository.findByEmail(data.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação expirado")
        }

        if (user.tempCode != data.code.toString()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação inválido")
        }

        val savedUser = repository.save(user)

        return authenticateAndGenerateToken(savedUser)
    }

    fun generateSecureCode(): String {
        val random = SecureRandom()
        val code = random.nextInt(900000) + 100000
        return code.toString()
    }

    fun findByEmail(email: UserDTO.RequestEmail): ResponseEntity<User> {
        val user = repository.findByEmail(email.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        return ResponseEntity.ok(user)
    }

    fun sendPayment(payment: UserDTO.RequestPayment): ResponseEntity<String> {
        val email = jwtUtil.extractEmail(payment.token)
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        user.hasConfirmedPayment = true
        user.account!!.payment = payment.payment
        repository.save(user)
        return ResponseEntity.ok("Método de pagamento confirmado com sucesso")
    }

    fun changePassword(request: UserDTO.RequestChangePassword): ResponseEntity<String> {
        val email = jwtUtil.extractEmail(request.token)
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        user.password = securityConfig.bCryptPasswordEncoder().encode(request.password)
        repository.save(user)
        return ResponseEntity.ok("Senha alterada com sucesso")
    }

    fun get(id: Long): UserDTO.Response {
        val user = repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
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

    fun getByToken(request: UserDTO.RequestToken): ResponseEntity<UserDTO.Response> {
        val email = jwtUtil.extractEmail(request.token)
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val account = user.account ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account inexistente")
        val userId = account.user.id ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User ID inexistente na Account")
        val payment = account.payment ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Payment inexistente na Account")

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
                user.tempCode?: "", // atribute always exists
                user.codeExpiration?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))?: "", // atribute always exists
                user.hasCofirmedEmail == true, // atribute always exists
                user.hasConfirmedPayment == true, // atribute always exists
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

    fun getDataByToken(user: UserDTO.RequestToken): UserDTO.DebugResponse {
        val email = jwtUtil.extractEmail(user.token)
        val usr = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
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

    fun delete(id: Long) {
        repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        }
        repository.deleteById(id)
    }

    fun update(id: Long, userAtt: UserDTO.Request): UserDTO.Response {
        val user = repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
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
    fun isChildProfileLogged(request: UserDTO.RequestToken): Boolean {
        // Busca o usuário através do token
        val email = jwtUtil.extractEmail(request.token)
        val user = repository.findByEmail(email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        // Checa se o usuário tem uma conta associada
        val account = user.account ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account inexistente")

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