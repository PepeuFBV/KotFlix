package softwareengineers.kotflix.repository.h2

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.h2.User

@Repository
interface UserRepository: JpaRepository<User, Long> {
    fun findByEmail(email: String): User?
    fun findByToken(token: String): User?
}