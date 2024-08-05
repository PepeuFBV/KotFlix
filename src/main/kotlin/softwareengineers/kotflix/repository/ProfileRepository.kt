package softwareengineers.kotflix.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.Profile

@Repository
interface ProfileRepository: JpaRepository<Profile, Long> {
}