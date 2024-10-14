package softwareengineers.kotflix.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.service.ProfileService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import softwareengineers.kotflix.service.UserService
import java.lang.IllegalArgumentException
import java.util.NoSuchElementException

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/profiles")
class ProfileController @Autowired constructor(
    private val profileService: ProfileService,
    private val userService: UserService
) {
    // Cria um novo perfil, recebe (nome, imagem, isChildProfile) no body
    @PostMapping("/create")
    fun createProfile(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: ProfileDTO.Request
    ): ResponseEntity<ProfileDTO.Response> {
        request.accountId = getAccountId(jwt.subject)
        return try {
            val profileResponse = profileService.saveProfile(request)
            ResponseEntity.status(HttpStatus.CREATED).body(profileResponse)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null)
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
    @PutMapping("/is_child_profile")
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
    @GetMapping("/not_logged")
    fun findProfilesNotLogged(
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<List<ProfileDTO.Response>> {
        return try {
            val profilesResponse = profileService.findNotLoggedProfiles(getAccountId(jwt.subject))
            ResponseEntity.ok(profilesResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // Retorna erro 404 se nenhum perfil for encontrado
        }
    }

    // Encontra um perfil logado de uma conta
    @GetMapping("/logged")
    fun findLoggedProfile(
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.findLoggedProfile(getAccountId(jwt.subject))
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se nenhum perfil for encontrado
        }
    }

    // Obtém todos os perfis de uma conta
    @GetMapping("/account/{accountId}")
    fun findProfilesByAccountId(
        @AuthenticationPrincipal jwt: Jwt
    ): ResponseEntity<List<ProfileDTO.Response>> {
        return try {
            val profilesResponse = profileService.findProfilesByAccountId(getAccountId(jwt.subject))
            ResponseEntity.ok(profilesResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList()) // Retorna erro 404 se nenhum perfil for encontrado
        }
    }

    // Método auxiliar que obtém o id da conta do usuário logado
    private fun getAccountId(email: String): Long {
        val user = userService.loadUserByUsername(email)
        val account = user.account ?: throw IllegalStateException()
        return account.id!!
    }
}