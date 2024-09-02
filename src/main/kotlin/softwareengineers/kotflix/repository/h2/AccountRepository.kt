package softwareengineers.kotflix.repository.h2

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.h2.Account

@Repository
interface AccountRepository : JpaRepository<Account, Long> {
}