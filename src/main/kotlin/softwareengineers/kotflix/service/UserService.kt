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

    fun register(request: UserDTO.Request): UserDTO.Response {

        // Check if an account with the same email already exists
        val existingUser = repository.findByEmail(request.email)
        if (existingUser != null) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Já existe uma conta cadastrada com este email")
        }

        // Encrypt the password
        val encryptedPassword = passwordEncoder.encode(request.password)

        // Create a new user with the encrypted password
        val user = User(
            email = request.email,
            password = encryptedPassword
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
                profile.isChildProfile
            )
        }

        return UserDTO.Response(
            id = updatedUser.id!!,
            email = updatedUser.email,
            account = AccountDTO.Response(
                savedAccount.id!!,
                savedAccount.creationDate,
                savedAccount.payment!!,
                profilesDTO
            )
        )
    }

    fun login(request: UserDTO.Request): UserDTO.Response {
        val user = repository.findByEmail(request.email) ?:
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email e/ou senha inválidos")

        return if (passwordEncoder.matches(request.password, user.password)) {
            val account = user.account!!
            val profilesDTO = account.profiles.map { profile ->
                ProfileDTO.Response(
                    profile.id!!,
                    profile.name,
                    profile.image,
                    profile.isChildProfile
                )
            }
            UserDTO.Response(
                user.id!!, user.email, AccountDTO.Response(account.id!!, account.creationDate, account.payment!!, profilesDTO))
        } else {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email e/ou senha inválidos")
        }
    }

    fun sendEmailCode(user: UserDTO.RequestCode): UserDTO.ResponseCode {
        val generatedCode = generateSecureCode()

        emailService.sendEmail("recipient@example.com", "KotFlix - Código de Confirmação",
            "Seu código de confirmação é $generatedCode"
        )

        return UserDTO.ResponseCode(1)
    }

    fun generateSecureCode(): String {
        val random = SecureRandom()
        val code = random.nextInt(900000) + 100000
        return code.toString()
    }

    fun findByEmail(email: UserDTO.RequestEmail): UserDTO.Response? {
        val user = repository.findByEmail(email.email)
        return if (user != null) {
            val account = user.account!!
            val profilesDTO = account.profiles.map { profile ->
                ProfileDTO.Response(
                    profile.id!!,
                    profile.name,
                    profile.image,
                    profile.isChildProfile
                )
            }
            UserDTO.Response(
                user.id!!,
                user.email,
                AccountDTO.Response(
                    account.id!!,
                    account.creationDate,
                    account.payment!!,
                    profilesDTO
                )
            )
        } else {
            null
        }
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
                profile.isChildProfile
            )
        }
        return UserDTO.Response(
            user.id!!,
            user.email,
            AccountDTO.Response(
                account.id!!,
                account.creationDate,
                account.payment!!,
                profilesDTO
            )
        )
    }

    fun getAll(): List<UserDTO.Response> {
        return repository.findAll().map {
            val account = it.account!!
            val profilesDTO = account.profiles.map { profile ->
                ProfileDTO.Response(
                    profile.id!!,
                    profile.name,
                    profile.image,
                    profile.isChildProfile
                )
            }
            UserDTO.Response(
                it.id!!,
                it.email,
                AccountDTO.Response(
                    account.id!!,
                    account.creationDate,
                    account.payment!!,
                    profilesDTO
                )
            )
        }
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
                profile.isChildProfile
            )
        }
        return UserDTO.Response(
            savedUser.id!!,
            savedUser.email,
            AccountDTO.Response(
                account.id!!,
                account.creationDate,
                account.payment!!,
                profilesDTO
            )
        )
    }

}