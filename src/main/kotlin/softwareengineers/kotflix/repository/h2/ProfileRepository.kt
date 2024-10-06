package softwareengineers.kotflix.repository.h2

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.h2.Profile

@Repository
interface ProfileRepository : JpaRepository<Profile, Long> {

    // retorna uma lista de perfis a partir de um ID de conta
    fun findByAccountId(accountId: Long): List<Profile>

    fun findByLoggedTrueAndAccountId(accountId: Long): Profile?

    // retorna uma lista de perfis que não estão logados
    fun findByLoggedFalseAndAccountId(accountId: Long): List<Profile>
}