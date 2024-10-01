package softwareengineers.kotflix.service

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.dto.AccountDTO
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.model.entity.h2.Account
import softwareengineers.kotflix.model.entity.h2.User
import softwareengineers.kotflix.repository.h2.UserRepository
import softwareengineers.kotflix.utils.EmailService
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.security.SecureRandom

@Service
class UserService @Autowired constructor(
    private val repository: UserRepository,
    private val accountService: AccountService,
    private val passwordEncoder: PasswordEncoder,
    private val emailService: EmailService
) {

    fun register(request: UserDTO.Request): UserDTO.TokenResponse {
        // Check if an account with the same email already exists
        val existingUser = repository.findByEmail(request.email)
        if (existingUser != null) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta cadastrada com este email")
        }

        // Encrypt the password
        val encryptedPassword = passwordEncoder.encode(request.password)

        // Generate a token for the user
        val token = generateUserToken()

        // Create a new user with the encrypted password
        val user = User(
            email = request.email,
            password = encryptedPassword,
            hasCofirmedEmail = false,
            hasConfirmedPayment = false,
            token = token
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
        val profilesDTO = savedAccount.profiles.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile,
                profile.logged
            )
        }

        return UserDTO.TokenResponse(
            token
        )
    }

    fun login(request: UserDTO.Request): UserDTO.Token {
        // Check if the user exists
        val user = repository.findByEmail(request.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        // If the user hasnt confirmed payment, throw an exception
        if (!passwordEncoder.matches(request.password, user.password)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Senha incorreta")
        }

        // Generate a new token for the user
        user.token = generateUserToken()
        repository.save(user)

        return UserDTO.Token(
            token = user.token!!,
            hasConfirmedEmail = user.hasCofirmedEmail!!,
            hasConfirmedPayment = user.hasConfirmedPayment!!
        )
    }

    fun getAllProfiles(user: UserDTO.RequestToken): List<UserDTO.ProfileResponse> {
        val usr = repository.findByToken(user.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        val account = usr.account ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account inexistente") // should never trigger
        val profiles = account.profiles.map { profile ->
            UserDTO.ProfileResponse(
                profile.id!!,
                profile.name,
                profile.image
            )
        }
        return profiles
    }

    fun getProfile(user: UserDTO.RequestProfile): UserDTO.ProfileFullResponse {
        val usr = repository.findByToken(user.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        val account = usr.account ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account inexistente") // should never trigger
        val profile = account.profiles.find { it.id == user.profileId } ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil inexistente")
        return UserDTO.ProfileFullResponse(
            profile.id!!,
            profile.name,
            profile.image,
            profile.isChildProfile,
        )
    }

    fun getSettingsByToken(request: UserDTO.RequestSettings): UserDTO.SettingsResponse {
        val user = repository.findByToken(request.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        val account = user.account ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account inexistente")
        val profile = account.profiles.find { it.id == request.profileId } ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil inexistente")
        val profiles = account.profiles.filter { it.id != request.profileId }.map { currentProfile ->
            UserDTO.ProfileFullResponse(
                currentProfile.id!!,
                currentProfile.name,
                currentProfile.image,
                currentProfile.isChildProfile,
            )
        }
        return UserDTO.SettingsResponse(
            user.hasConfirmedPayment!!,
            UserDTO.ProfileFullResponse(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile
            ),
            profiles
        )
    }

    fun sendEmailCode(user: UserDTO.RequestToken): ResponseStatusException {
        val usr = repository.findByToken(user.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val generatedCode = generateSecureCode()
        usr.tempCode = generatedCode
        usr.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(usr.email, "KotFlix - Código de Confirmação",
            "Seu código de confirmação é $generatedCode e é válido por 15 minutos")

        repository.save(usr)

        return ResponseStatusException(HttpStatus.OK, "Código enviado com sucesso")
    }

    fun sendEmailCodeEmail(usr: UserDTO.RequestEmail): ResponseStatusException {
        val user = repository.findByEmail(usr.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val generatedCode = generateSecureCode()
        user.tempCode = generatedCode
        user.codeExpiration = LocalDateTime.now().plusMinutes(15)

        emailService.sendEmail(user.email, "KotFlix - Código de Confirmação",
            "Seu código de confirmação é $generatedCode e é válido por 15 minutos")

        repository.save(user)

        return ResponseStatusException(HttpStatus.OK, "Código enviado com sucesso")
    }

    fun confirmCode(data: UserDTO.RequestCode): UserDTO.Token {
        val user = repository.findByToken(data.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação expirado")
        }

        if (user.tempCode != data.code.toString()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação inválido")
        }

        user.hasCofirmedEmail = true
        val savedUser = repository.save(user)

        return UserDTO.Token(
            token = savedUser.token!!,
            hasConfirmedEmail = savedUser.hasCofirmedEmail!!,
            hasConfirmedPayment = savedUser.hasConfirmedPayment!!
        )
    }

    fun confirmCodeEmail(data: UserDTO.RequestCodeEmail): UserDTO.TokenResponse {
        val user = repository.findByEmail(data.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val expirationDate = user.codeExpiration?.let { LocalDateTime.parse(it.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) }

        if (LocalDateTime.now().isAfter(expirationDate)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação expirado")
        }

        if (user.tempCode != data.code.toString()) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Código de confirmação inválido")
        }

        val savedUser = repository.save(user)

        return UserDTO.TokenResponse(
            savedUser.token!!
        )
    }

    fun generateSecureCode(): String {
        val random = SecureRandom()
        val code = random.nextInt(900000) + 100000
        return code.toString()
    }

    fun generateUserToken(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#\$%^&*()-_=+[]{}|;:,.<>?/~`"
        val random = SecureRandom()
        return (1..10)
            .map { chars[random.nextInt(chars.length)] }
            .joinToString("")
    }

    fun findByEmail(email: UserDTO.RequestEmail): ResponseStatusException {
        val user = repository.findByEmail(email.email) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        return ResponseStatusException(HttpStatus.OK, "Usuário encontrado")
    }

    fun sendPayment(payment: UserDTO.RequestPayment): ResponseStatusException {
        val user = repository.findByToken(payment.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        user.hasConfirmedPayment = true
        user.account!!.payment = payment.payment
        repository.save(user)
        return ResponseStatusException(HttpStatus.OK, "Método de pagamento confirmado com sucesso")
    }

    fun changePassword(request: UserDTO.RequestChangePassword): ResponseStatusException {
        val user = repository.findByToken(request.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        user.password = passwordEncoder.encode(request.password)
        repository.save(user)
        return ResponseStatusException(HttpStatus.OK, "Senha alterada com sucesso")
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
                account.payment!!,
                profilesDTO
            )
        )
    }

    fun getByToken(request: UserDTO.RequestToken): UserDTO.Response {
        val user = repository.findByToken(request.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")

        val account = user.account ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Account inexistente")
        val userId = account.user?.id ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "User ID inexistente na Account")
        val payment = account.payment ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Payment inexistente na Account")

        val profiles = account.profiles?.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile,
                profile.logged
            )
        } ?: emptyList()

        return UserDTO.Response(
            user.id!!,
            user.email,
            AccountDTO.Response(
                userId,
                account.creationDate,
                payment,
                profiles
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
                user.token?: "", // atribute always exists
                user.tempCode?: "", // atribute always exists
                user.codeExpiration?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))?: "", // atribute always exists
                user.hasCofirmedEmail?: false, // atribute always exists
                user.hasConfirmedPayment?: false, // atribute always exists
                AccountDTO.Response(
                    user.account!!.user.id!!,
                    user.account!!.creationDate,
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
        val usr = repository.findByToken(user.token) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário inexistente")
        return UserDTO.DebugResponse(
            usr.id!!,
            usr.email,
            usr.password,
            usr.token!!,
            usr.tempCode!!,
            usr.codeExpiration?.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))!!,
            usr.hasCofirmedEmail!!,
            usr.hasConfirmedPayment!!,
            AccountDTO.Response(
                usr.account!!.user.id!!,
                usr.account!!.creationDate,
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
                account.payment!!,
                profilesDTO
            )
        )
    }

}