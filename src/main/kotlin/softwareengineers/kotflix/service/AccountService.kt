package softwareengineers.kotflix.service

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import softwareengineers.kotflix.model.dto.AccountDTO
import softwareengineers.kotflix.model.dto.ProfileDTO
import softwareengineers.kotflix.model.entity.h2.Account
import softwareengineers.kotflix.repository.h2.AccountRepository

@Service
class AccountService @Autowired constructor(private val repository: AccountRepository) {

    fun register(account: Account): Account {
        return repository.save(account)
    }

    fun get(id: Long): AccountDTO.Response {
        val account = repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Conta inexistente")
        }
        val profilesDTO = account.profiles.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile
            )
        }
        return AccountDTO.Response(
            account.id!!,
            account.payment!!,
            account.creationDate,
            profilesDTO
        )
    }

    fun getAll(): List<AccountDTO.Response> {
        return repository.findAll().map {
            val profilesDTO = it.profiles.map { profile ->
                ProfileDTO.Response(
                    profile.id!!,
                    profile.name,
                    profile.image,
                    profile.isChildProfile
                )
            }
            AccountDTO.Response(
                it.id!!,
                it.payment!!,
                it.creationDate,
                profilesDTO
            )
        }
    }

    fun delete(id: Long) {
        repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Conta inexistente")
        }
        repository.deleteById(id)
    }

    fun update(id: Long, accountAtt: AccountDTO.Request): AccountDTO.Response {
        val account = repository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "Conta inexistente")
        }

        val savedAccount = repository.save(account)
        val profilesDTO = savedAccount.profiles.map { profile ->
            ProfileDTO.Response(
                profile.id!!,
                profile.name,
                profile.image,
                profile.isChildProfile
            )
        }
        return AccountDTO.Response(
            savedAccount.id!!,
            savedAccount.payment!!,
            savedAccount.creationDate,
            profilesDTO
        )
    }

}