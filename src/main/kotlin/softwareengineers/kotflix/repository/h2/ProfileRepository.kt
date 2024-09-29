package softwareengineers.kotflix.repository.h2

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import softwareengineers.kotflix.model.entity.h2.Profile

@Repository
interface ProfileRepository : JpaRepository<Profile, Long> {

    // retorna uma lista de perfis a partir de um ID de conta
    fun findByAccountId(accountId: Long): List<Profile>

    fun findByLoggedTrueAndAccountId(accountId: Long): Profile?
}