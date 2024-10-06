package softwareengineers.kotflix.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.service.ProfileService
import org.springframework.beans.factory.annotation.Autowired
import java.lang.IllegalArgumentException
import java.util.NoSuchElementException

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/profiles")
class ProfileController @Autowired constructor(
    private val profileService: ProfileService
) {
    // Cria um novo perfil, recebe (accountId, nome, imagem, isChildProfile) no body
    @PostMapping
    fun createProfile(@Valid @RequestBody request: ProfileDTO.Request): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.saveProfile(request)
            ResponseEntity.status(HttpStatus.CREATED).body(profileResponse)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se a conta não for encontrada
        }
    }

    // Deleta um perfil por ID
    @DeleteMapping("/{id}")
    fun deleteProfile(@PathVariable id: Long): ResponseEntity<Void> {
        return try {
            profileService.deleteProfileById(id)
            ResponseEntity.noContent().build() // Retorna 204 No Content após a exclusão
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build() // Retorna erro 404 se o perfil não for encontrado
        }
    }

    // Atualiza um perfil existente recebendo (id, nome, imagem, isChildProfile)
    @PutMapping
    fun updateProfile(
        @Valid @RequestBody request: ProfileDTO.RequestProfile
    ): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.updateProfile(request)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se o perfil não for encontrado
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    // Obtém um perfil por ID
    @GetMapping("/{id}")
    fun findProfileById(@PathVariable id: Long): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.findProfileById(id)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se o perfil não for encontrado
        }
    }

    // Pode ser útil ou não, depende do contexto
    @PutMapping("/{id}/isLogged")
    fun updateIsLoggedById(@PathVariable id: Long, @RequestParam isLogged: Boolean): ResponseEntity<Void> {
        profileService.updateLoggedStatus(id, isLogged)
        return ResponseEntity.noContent().build() // Retorna 204 No Content após a atualização
    }

    // loga um perfil (percorre todos os perfis da conta e desloga todos, depois loga o perfil desejado)
    @PutMapping("/login/{id}")
    fun loginProfile(@PathVariable id: Long): ResponseEntity<Void> {
        profileService.loginProfile(id)
        return ResponseEntity.noContent().build() // Retorna 204 No Content após a atualização
    }

    // Atualiza o nome de um perfil, recebe (id, nome) no body
    @PutMapping("/name")
    fun updateProfileName(
        @Valid @RequestBody request: ProfileDTO.RequestName
    ): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.updateProfileName(request)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se o perfil não for encontrado
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    // Atualiza a imagem de um perfil, recebe (id, imagem) no body
    @PutMapping("/image")
    fun updateProfileImage(
        @Valid @RequestBody request: ProfileDTO.RequestImage
    ): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.updateProfileImage(request)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se o perfil não for encontrado
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    // Atualiza o campo isChildProfile de um perfil, recebe (id, isChildProfile) no body
    @PutMapping("/isChildProfile")
    fun updateIsChildProfileById(
        @Valid @RequestBody request: ProfileDTO.RequestIsChildProfile
    ): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.updateProfileIsChild(request)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se o perfil não for encontrado
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    // Obtém todos os perfis que não estão logados de uma conta
    @GetMapping("/account/not-logged/{accountId}")
    fun findProfilesNotLogged(@PathVariable accountId: Long): ResponseEntity<List<ProfileDTO.Response>> {
        return try {
            val profilesResponse = profileService.findNotLoggedProfiles(accountId)
            ResponseEntity.ok(profilesResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // Retorna erro 404 se nenhum perfil for encontrado
        }
    }

    // Encontra um perfil logado de uma conta
    @GetMapping("/account/logged/{accountId}")
    fun findLoggedProfile(@PathVariable accountId: Long): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.findLoggedProfile(accountId)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se nenhum perfil for encontrado
        }
    }

    // Obtém todos os perfis de uma conta
    @GetMapping("/account/{accountId}")
    fun findProfilesByAccountId(@PathVariable accountId: Long): ResponseEntity<List<ProfileDTO.Response>> {
        return try {
            val profilesResponse = profileService.findProfilesByAccountId(accountId)
            ResponseEntity.ok(profilesResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // Retorna erro 404 se nenhum perfil for encontrado
        }
    }
}