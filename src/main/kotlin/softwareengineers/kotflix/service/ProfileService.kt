package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.repository.h2.ProfileRepository

@Service
class ProfileService @Autowired constructor(private val repository: ProfileRepository) {

}