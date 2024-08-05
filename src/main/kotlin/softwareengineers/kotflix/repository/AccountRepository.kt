package softwareengineers.kotflix.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.Account

@Repository
interface AccountRepository : JpaRepository<Account, Long> {
}