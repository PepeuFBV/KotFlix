package softwareengineers.kotflix.service

import jakarta.persistence.EntityNotFoundException
import org.springframework.beans.factory.annotation.Autowired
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

    // Cria um novo perfil a partir de ProfileDTO.Request
    fun saveProfile(request: ProfileDTO.Request): ProfileDTO.Response {
        // Valida o request
        validateProfileRequest(request)

        // Cria a entidade Profile a partir do request
        val profile = toProfileEntity(request)

        // Valida a entidade Profile
        validateProfile(profile)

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

    // Método para encontrar um perfil logado de uma conta
    fun findLoggedProfile(accountId: Long): ProfileDTO.Response {
        // Busca um perfil logado de uma conta
        val profile = profileRepository.findByLoggedTrueAndAccountId(accountId)
            ?: throw NoSuchElementException("Nenhum perfil logado encontrado para a conta com ID $accountId")

        // Converte o perfil para um DTO de resposta e retorna
        return toProfileResponseDTO(profile)
    }

    //---------------------------------------------------------------------------------------------------------

    // Atualiza um perfil existente a partir de ProfileDTO.Request
    fun updateProfile(id: Long, request: ProfileDTO.Request): ProfileDTO.Response {
        // Valida o request
        validateProfileRequest(request)

        // Obtém o perfil existente
        val profile = profileRepository.findById(id).orElseThrow {
            NoSuchElementException("Perfil com ID $id não encontrado")
        }

        // Atualiza o perfil com os novos dados
        profile.name = request.name
        profile.image = request.image
        profile.isChildProfile = request.isChildProfile

        // Valida o perfil atualizado
        validateProfile(profile)

        // Salva o perfil atualizado no repositório
        val updatedProfile = profileRepository.save(profile)

        // Converte para DTO de resposta e retorna
        return toProfileResponseDTO(updatedProfile)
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
        require(request.image.isNotBlank()) { "A imagem do perfil não pode estar em branco." }
    }

    //---------------------------------------------------------------------------------------------------------

    // Validação manual do perfil
    private fun validateProfile(profile: Profile) {
        require(profile.name.isNotBlank()) { "O nome do perfil não pode estar em branco." }
        require(profile.image.isNotBlank()) { "A imagem do perfil não pode estar em branco." }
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