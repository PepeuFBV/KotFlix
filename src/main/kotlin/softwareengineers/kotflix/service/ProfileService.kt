package softwareengineers.kotflix.service

import jakarta.persistence.EntityNotFoundException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.model.entity.h2.Profile
import softwareengineers.kotflix.repository.h2.AccountRepository
import softwareengineers.kotflix.repository.h2.ProfileRepository

@Service
class ProfileService @Autowired constructor(
    private val profileRepository: ProfileRepository,
    private val accountRepository: AccountRepository
) {
    //---------------------------------------------------------------------------------------------------------

    // Cria um novo perfil a partir de ProfileDTO.Request (id da conta, nome, imagem, se é um perfil de criança)
    fun saveProfile(request: ProfileDTO.Request): ProfileDTO.Response {
        // Valida o request
        validateProfileRequest(request)

        // Cria a entidade Profile a partir do request
        val profile = toProfileEntity(request)

        // Valida a entidade Profile
        validateProfile(profile)

        // Verifica se a conta associada ao perfil existe
        accountRepository.findById(request.accountId)
            .orElseThrow { EntityNotFoundException("Conta não encontrada para o id: ${profile.account.id}") }

        // Salva o perfil no repositório
        val savedProfile = profileRepository.save(profile)

        // Converte para DTO de resposta e retorna
        return toProfileResponseDTO(savedProfile)
    }

    //---------------------------------------------------------------------------------------------------------

    // Método para trocar o valor de isLogged de um perfil
    // Esse id é o id do perfil.
    @Transactional // Necessário para garantir a integridade da transação
    fun updateLoggedStatus(id: Long, logged: Boolean) {
        val profile = profileRepository.findById(id)
        if (profile.isPresent) {
            profile.get().logged = logged
            profileRepository.save(profile.get()) // Salva a entidade atualizada
        } else {
            throw NoSuchElementException("Perfil com ID $id não encontrado")
        }
    }

    //---------------------------------------------------------------------------------------------------------

    // Método que loga um perfil e deslogando todos os outros perfis da conta
    @Transactional
    fun loginProfile(id: Long) {
        val profile = profileRepository.findById(id)
        if (profile.isPresent) {
            val account = profile.get().account
            val profiles = profileRepository.findByAccountId(account.id!!)
            profiles.forEach {
                it.logged = false
                profileRepository.save(it)
            }
            profile.get().logged = true
            profileRepository.save(profile.get())
        } else {
            throw NoSuchElementException("Perfil com ID $id não encontrado")
        }
    }

    //---------------------------------------------------------------------------------------------------------

    // Método que retorna todos os perfis que não estão logados com base no id da conta
    fun findNotLoggedProfiles(accountId: Long): List<ProfileDTO.Response> {
        // Busca todos os perfis que não estão logados
        val profiles = profileRepository.findByLoggedFalseAndAccountId(accountId)

        // Se a lista de perfis estiver vazia, lança uma exceção
        if (profiles.isEmpty()) {
            throw NoSuchElementException("Nenhum perfil encontrado para a conta com ID $accountId")
        }

        // Converte a lista de perfis para uma lista de DTOs de resposta
        return profiles.map { toProfileResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    // Método para encontrar um perfil logado de uma conta
    fun findLoggedProfile(accountId: Long): ProfileDTO.Response {
        // Busca um perfil logado de uma conta
        val profile = profileRepository.findByLoggedTrueAndAccountId(accountId)
            ?: throw NoSuchElementException("Nenhum perfil logado encontrado para a conta com ID $accountId")

        // Converte o perfil para um DTO de resposta e retorna
        return toProfileResponseDTO(profile)
    }

    //---------------------------------------------------------------------------------------------------------

    // Método para atualizar alguns campos de um perfil
    @Transactional
    fun updateProfile(responseProfile: ProfileDTO.RequestProfile): ProfileDTO.Response {
        val profile = profileRepository.findByIdOrNull(responseProfile.id)
            ?: throw NoSuchElementException("Perfil com ID ${responseProfile.id} não encontrado")

        profile.name = responseProfile.name
        profile.image = responseProfile.image
        profile.isChildProfile = responseProfile.isChildProfile

        profileRepository.save(profile) // Salva a entidade atualizada
        return toProfileResponseDTO(profile)
    }

    //---------------------------------------------------------------------------------------------------------

    // Método para atualizar o nome de um perfil
    @Transactional
    fun updateProfileName(requestName : ProfileDTO.RequestName): ProfileDTO.Response {
        val profile = profileRepository.findByIdOrNull(requestName.id)
            ?: throw NoSuchElementException("Perfil com ID $requestName.id não encontrado")

        profile.name = requestName.name
        profileRepository.save(profile) // Salva a entidade atualizada
        return toProfileResponseDTO(profile)
    }

    //---------------------------------------------------------------------------------------------------------

    // Método para atualizar a imagem de um perfil
    @Transactional
    fun updateProfileImage(requestImage: ProfileDTO.RequestImage): ProfileDTO.Response {
        val profile = profileRepository.findByIdOrNull(requestImage.id)
            ?: throw NoSuchElementException("Perfil com ID ${requestImage.id} não encontrado")

        profile.image = requestImage.image
        profileRepository.save(profile) // Salva a entidade atualizada
        return toProfileResponseDTO(profile)
    }

    //---------------------------------------------------------------------------------------------------------

    // Método para atualizar o campo isChildProfile de um perfil
    @Transactional
    fun updateProfileIsChild(requestIsChildProfile: ProfileDTO.RequestIsChildProfile): ProfileDTO.Response {
        val profile = profileRepository.findByIdOrNull(requestIsChildProfile.id)
            ?: throw NoSuchElementException("Perfil com ID ${requestIsChildProfile.id} não encontrado")

        profile.isChildProfile = requestIsChildProfile.isChildProfile
        profileRepository.save(profile) // Salva a entidade atualizada
        return toProfileResponseDTO(profile)
    }

    //---------------------------------------------------------------------------------------------------------

    // Deleta um perfil existente por ID
    fun deleteProfileById(id: Long) {
        // Verifica se o perfil com o ID fornecido existe
        if (!profileRepository.existsById(id)) {
            throw NoSuchElementException("Perfil com ID $id não encontrado.")
        }

        // Deleta o perfil
        profileRepository.deleteById(id)
    }

    //---------------------------------------------------------------------------------------------------------

    // Obtém todos os perfis de uma conta
    fun findProfilesByAccountId(accountId: Long): List<ProfileDTO.Response> {
        // Busca todos os perfis de uma conta
        val profiles = profileRepository.findByAccountId(accountId)

        // Se a lista de perfis estiver vazia, lança uma exceção
        if (profiles.isEmpty()) {
            throw NoSuchElementException("Nenhum perfil encontrado para a conta com ID $accountId")
        }

        // Converte a lista de perfis para uma lista de DTOs de resposta
        return profiles.map { toProfileResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    // Obtém um perfil por ID
    fun findProfileById(id: Long): ProfileDTO.Response {
        val profile = profileRepository.findById(id).orElseThrow {
            NoSuchElementException("Perfil com ID $id não encontrado")
        }
        return toProfileResponseDTO(profile)
    }

    //---------------------------------------------------------------------------------------------------------

    fun toProfileEntity(request: ProfileDTO.Request): Profile {
        val account = accountRepository.findById(request.accountId)
            .orElseThrow { EntityNotFoundException("Conta não encontrada para o id: ${request.accountId}") }

        return Profile(
            name = request.name,
            image = request.image,
            isChildProfile = request.isChildProfile,
            account = account
        )
    }

    //---------------------------------------------------------------------------------------------------------

    // Valida o request do perfil enviado pelo usuário manualmente
    private fun validateProfileRequest(request: ProfileDTO.Request) {
        requireNotNull(request.accountId) { "A conta associada ao perfil não pode ser nula." }
        require(request.name.isNotBlank()) { "O nome do perfil não pode estar em branco." }
        requireNotNull(request.image) { "A imagem do perfil não pode estar em branco." }
    }

    //---------------------------------------------------------------------------------------------------------

    // Validação manual do perfil
    private fun validateProfile(profile: Profile) {
        require(profile.name.isNotBlank()) { "O nome do perfil não pode estar em branco." }
        requireNotNull(profile.image) { "A imagem do perfil não pode estar em branco." }
        requireNotNull(profile.account) { "A conta associada ao perfil não pode ser nula." }
    }

    //---------------------------------------------------------------------------------------------------------

    // Converte a entidade Profile para ProfileDTO.Response
    private fun toProfileResponseDTO(profile: Profile): ProfileDTO.Response {
        return ProfileDTO.Response(
            id = profile.id ?: throw IllegalArgumentException("ID do perfil não pode ser nulo"),
            name = profile.name,
            image = profile.image,
            isChildProfile = profile.isChildProfile,
            logged = profile.logged
        )
    }
}