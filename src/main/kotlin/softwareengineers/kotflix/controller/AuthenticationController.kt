package softwareengineers.kotflix.controller;

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.ResponseEntity
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController;
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.repository.h2.UserRepository

//@RestController
//@RequestMapping("/auth")
//public class AuthenticationController @Autowired constructor(
//    private val jwtEncoder: JwtEncoder,
//    private val userRepo: UserRepository
//) {
//
//    @PostMapping("/login")
//    public fun login(@RequestBody loginRequest: UserDTO.Request): ResponseEntity<UserDTO.Response> {
//        val user = userRepo.findByEmail(loginRequest.email)
//        if (user == null || user.password != loginRequest.password) {
//            return ResponseEntity.badRequest().build()
//        }
//
//        return ResponseEntity.ok().build()
//    }
//
//}