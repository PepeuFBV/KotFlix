package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.AccountDTO
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.model.entity.h2.Account
import softwareengineers.kotflix.repository.h2.AccountRepository

@Service
class AccountService @Autowired constructor(
    private val repository: AccountRepository,
    private val profileService: ProfileService
)
{
    // Não faz o menor sentido separar o usuário da conta para depois criar os dois.
    // -----------------------------------------------------------------------------------------------------------------

    fun register(account: Account): Account {
        return repository.save(account)
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Deleta uma conta por ID
    fun deleteAccountById(id: Long) {
        // Verifica se a conta existe
        if (!repository.existsById(id)) {
            throw NoSuchElementException("Conta com ID $id não encontrada")
        }

        repository.deleteById(id)
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Atualiza uma conta existente
    fun updateAccount(id: Long, request: AccountDTO.Request): AccountDTO.Response {
        // Valida o request
        validateAccountRequest(request)

        // Obtém a conta existente
        val account = repository.findById(id).orElseThrow {
            NoSuchElementException("Conta com ID $id não encontrada")
        }

        // Atualiza a data de criação
        account.creationDate = request.creationDate

        // Atualiza o método de pagamento e os perfis
        account.payment = request.payment

        // Atualiza os perfis
        account.profiles = request.profiles.map { profileDTO ->
            profileService.toProfileEntity(profileDTO)
        }

        // Valida a conta atualizada
        validateAccount(account)

        // Salva a conta atualizada no repositório
        val updatedAccount = repository.save(account)

        // Converte para DTO de resposta e retorna
        return toAccountResponseDTO(updatedAccount)
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Cria uma nova conta
    fun saveAccount(request: AccountDTO.CreateRequest): AccountDTO.Response {
        // Valida o request
        validateCreateAccountRequest(request)

        // Cria a entidade Account a partir do request
        val account = toAccountEntity(request)

        // Valida a entidade Account
        validateAccount(account)

        // Salva a conta no repositório
        val savedAccount = repository.save(account)

        // Converte para DTO de resposta e retorna
        return toAccountResponseDTO(savedAccount)
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Busca uma conta por ID
    fun findAccountById(id: Long): AccountDTO.Response {
        val account = repository.findById(id).orElseThrow {
            NoSuchElementException("Conta com ID $id não encontrada")
        }
        return toAccountResponseDTO(account)
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Cria uma entidade Account a partir de um AccountDTO.CreateRequest
    private fun toAccountEntity(request: AccountDTO.CreateRequest): Account {
        return Account(
            user = request.user,
            creationDate = request.creationDate,
            payment = request.payment
        )
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Validação manualmente de um AccountDTO.CreateRequest

    private fun validateCreateAccountRequest(request: AccountDTO.CreateRequest) {
        require(request.payment.isNotEmpty()) {"O método de pagamento não pode estar vazio."}
        require(request.creationDate.isNotBlank()) { "A data de criação não pode ser nula." }
        requireNotNull(request.user) {"A conta deve pertencer a um usuário."}
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Valida manualmente um AccountDTO.Request enviado pelo usuário
    private fun validateAccountRequest(request: AccountDTO.Request) {
        require(request.payment.isNotEmpty()) {"O método de pagamento não pode estar vazio."}
        require(request.creationDate.isNotBlank()) { "A data de criação não pode ser nula." }
        require(request.profiles.isNotEmpty()) {"A conta deve ter pelo menos um perfil."}
        requireNotNull(request.user) {"A conta deve pertencer a um usuário."}
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Validação manualmente de um Account
    private fun validateAccount(account: Account) {
        account.payment?.let { require(it.isNotEmpty()) {"O método de pagamento não pode estar vazio."} }
        require(account.creationDate.isBlank()) { "A data de criação não pode ser nula." }
        requireNotNull(account.user) {"A conta deve pertencer a um usuário."}
    }

    // -----------------------------------------------------------------------------------------------------------------

    // Converte uma entidade Account para um AccountDTO.Response
    private fun toAccountResponseDTO(account: Account): AccountDTO.Response {
        return AccountDTO.Response(
            id = account.id ?: throw IllegalArgumentException("ID do perfil não pode ser nulo"),
            creationDate = account.creationDate,
            payment = account.payment ?: "pending",
            profiles = account.profiles.map { profile ->
                ProfileDTO.Response(
                    id = profile.id ?: throw IllegalArgumentException("ID do perfil não pode ser nulo"),
                    name = profile.name,
                    image = profile.image,
                    isChildProfile = profile.isChildProfile,
                    logged = profile.logged
                )
            }
        )
    }
}