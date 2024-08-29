package softwareengineers.kotflix.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.dto.UserDTO
import softwareengineers.kotflix.model.entity.User

@Repository
interface UserRepository: JpaRepository<User, Long> {
    fun findByEmail(email: String): User?
    fun findByToken(token: String): User?
}