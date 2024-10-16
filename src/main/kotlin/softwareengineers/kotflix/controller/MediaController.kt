package softwareengineers.kotflix.controller

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.*
import softwareengineers.kotflix.service.MediaService
import softwareengineers.kotflix.service.UserService

@CrossOrigin(origins=["*"])
@RestController
@RequestMapping("/media")
class MediaController @Autowired constructor(
    private val mediaService: MediaService,
    private val userService: UserService
) {
    // endpoint to search for movies and series by title, actors and directors
    @GetMapping("/search/{title}")
    fun findMediaByTitle(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable title: String
    ): ResponseEntity<List<Any>> {
        if (title.isBlank()) {
            return ResponseEntity.badRequest().body(emptyList())
        }

        val media = mediaService.findGeneralMedia(title, isChild(jwt.subject))

        return if (media.isEmpty()) {
            ResponseEntity.status(HttpStatus.NOT_FOUND).body(emptyList())
        } else {
            ResponseEntity.ok(media)
        }
    }

    // Auxiliary method to get isChildProfile
    private fun isChild(email: String): Boolean {
        return userService.isChildProfileLogged(email)
    }
}