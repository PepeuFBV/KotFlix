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
@RequestMapping("/api/profiles")
class ProfileController @Autowired constructor(
    private val profileService: ProfileService
) {

    // Cria um novo perfil
    @PostMapping("/register")
    fun createProfile(@Valid @RequestBody request: ProfileDTO.Request): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.saveProfile(request)
            ResponseEntity.status(HttpStatus.CREATED).body(profileResponse)
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    @PostMapping("/register_by_token")
    fun createProfileByToken(@Valid @RequestBody request: ProfileDTO.RequestByToken) : ResponseEntity<Void> {
        return try {
            profileService.saveProfileByToken(request)
            ResponseEntity.status(HttpStatus.CREATED).build() // Retorna 201 Created após a criação
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().build() // Retorna erro 400 se houver problemas com o request
        }
    }

    // Atualiza o valor de isLogged de um perfil
    @PutMapping("/{id}/isLogged")
    fun updateIsLoggedById(@PathVariable id: Long, @RequestParam isLogged: Boolean): ResponseEntity<Void> {
        profileService.updateLoggedStatus(id, isLogged)
        return ResponseEntity.noContent().build() // Retorna 204 No Content após a atualização
    }

    // Encontra um perfil logado de uma conta
    @GetMapping("/logged/{accountId}")
    fun findLoggedProfile(@PathVariable accountId: Long): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.findLoggedProfile(accountId)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se nenhum perfil for encontrado
        }
    }

    // Atualiza um perfil existente
    @PutMapping("/{id}")
    fun updateProfile(
        @PathVariable id: Long,
        @Valid @RequestBody request: ProfileDTO.Request
    ): ResponseEntity<ProfileDTO.Response> {
        return try {
            val profileResponse = profileService.updateProfile(id, request)
            ResponseEntity.ok(profileResponse)
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(null) // Retorna erro 404 se o perfil não for encontrado
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(null) // Retorna erro 400 se houver problemas com o request
        }
    }

    @DeleteMapping("/{id}")
    fun deleteProfile(@PathVariable id: Long): ResponseEntity<Void> {
        return try {
            profileService.deleteProfileById(id)
            ResponseEntity.noContent().build() // Retorna 204 No Content após a exclusão
        } catch (e: NoSuchElementException) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).build() // Retorna erro 404 se o perfil não for encontrado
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