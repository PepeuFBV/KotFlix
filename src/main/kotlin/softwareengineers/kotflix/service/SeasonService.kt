package softwareengineers.kotflix.service

// importes
//---------------------------------------------------------------------------------------------------------

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.SeasonResponseDTO
import softwareengineers.kotflix.model.entity.mongo.Season
import softwareengineers.kotflix.repository.mongo.SeasonRepository

//---------------------------------------------------------------------------------------------------------

@Service
class SeasonService @Autowired constructor(
    private val repository: SeasonRepository
) {
    fun findSeasonByNumber(serieId: ObjectId, number: Int): SeasonResponseDTO? {
        require(number > 0) { "O número da temporada deve ser maior que 0." }
        val optionalSeason = repository.findBySerieIdAndNumber(serieId, number)
        return optionalSeason.map { toSeasonResponseDTO(it) }.orElse(null)
    }

    //---------------------------------------------------------------------------------------------------------

    fun findSeasonByTitle(title: String) : List<SeasonResponseDTO> { // Retorna uma ou mais temporadas pelo título
        require(title.isNotBlank()) { "O título da temporada deve ser válido." }
        val seasons = repository.findByTitleContains(title)
        return seasons.map { toSeasonResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findSeasonById(id: ObjectId) : SeasonResponseDTO? { // Retorna uma temporada pelo ID
        return repository.findById(id)
            .map { toSeasonResponseDTO(it) }
            .orElse(null)
    }

    //---------------------------------------------------------------------------------------------------------

    fun findAllSeasons(serieId: ObjectId) : List<SeasonResponseDTO> { // retorna todas as temporadas de uma série
        val seasons = repository.findBySerieId(serieId)

        if (seasons.isEmpty()) { // se a lista de temporadas estiver vazia

        }

        return seasons.map { toSeasonResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun save(season: Season) : SeasonResponseDTO { // salva uma temporada
        // não pode ter um ID pré-definido
        require(season.id == null) { "A temporada não pode ter um ID pré-definido." }
        validateSeason(season)
        val savedSeason = repository.save(season)
        return toSeasonResponseDTO(savedSeason)
    }

    //---------------------------------------------------------------------------------------------------------

    fun update(id: ObjectId,season: Season) : SeasonResponseDTO { // atualiza uma temporada
        if (!repository.existsById(id)) { // Verifica se a série com o ID fornecido existe
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        validateSeason(season)
        val seasonWithId = season.copy(id = id)
        val updatedSeason = repository.save(seasonWithId)
        return toSeasonResponseDTO(updatedSeason)
    }

    //---------------------------------------------------------------------------------------------------------

    fun delete(id: ObjectId) { // deleta uma temporada
        if (!repository.existsById(id)) { // se o episódio não existir
            throw IllegalArgumentException("Season com ID $id não encontrado.")
        }
        repository.deleteById(id)
    }

    //---------------------------------------------------------------------------------------------------------

    private fun validateSeason(season: Season) { // valida uma temporada
        requireNotNull(season.serieId) { "A temporada precisa pertencer a uma série!" }
        require(season.title.isNotBlank()) { "A temporada é necessário ter um nome válido!" }
        require(season.number > 0) { "A temporada deve ter um número válido!" }
    }

    //---------------------------------------------------------------------------------------------------------

    fun toSeasonResponseDTO(season: Season) : SeasonResponseDTO { // converte uma temporada para um SeasonResponseDTO
        return SeasonResponseDTO(
            id = season.id.toString(),
            episodeIds = season.episodeIds.map { it.toString() },
            serieId = season.serieId.toHexString(),
            title = season.title,
            number = season.number
        )
    }
}