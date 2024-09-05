package softwareengineers.kotflix.service

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.EpisodeResponseDTO
import softwareengineers.kotflix.model.entity.mongo.Episode
import softwareengineers.kotflix.repository.mongo.EpisodeRepository

@Service
class EpisodeService @Autowired constructor(
    private val repository: EpisodeRepository
) {

    // Returns a list of episodes by title
    fun findEpisodesByTitle(title: String) : List<EpisodeResponseDTO> {
        require(title.isNotBlank()) { "O título do episódio não pode estar em branco." }
        val episodes = repository.findByTitleContains(title)
        return episodes.map { toEpisodeResponseDTO(it) }
    }

    // Returns an episode by number
    fun findEpisodesByNumber(seasonId: ObjectId, number: Int) : EpisodeResponseDTO? {
        require(number > 0) { "O número do episódio deve ser maior que 0." }
        val optionalEpisodes = repository.findBySeasonIdAndNumber(seasonId, number)
        return optionalEpisodes.map { toEpisodeResponseDTO(it) }.orElse(null)
    }

    fun findEpisodeById(id: ObjectId) : EpisodeResponseDTO? { // param id is a string
        return repository.findById(id) // Returns Optional<Episode>
            .map { toEpisodeResponseDTO(it) }
            .orElse(null)
    }

    fun findAllEpisodes(seasonId: ObjectId) : List<EpisodeResponseDTO> {
        val episodes = repository.findBySeasonId(seasonId)

        if (episodes.isEmpty()) {
            throw IllegalArgumentException("Nenhum episódio encontrado para a temporada com ID $seasonId.")
        }

        return episodes.map { toEpisodeResponseDTO(it) }
    }

    fun saveEpisode(episode: Episode) : EpisodeResponseDTO {
        // Can't have a pre-defined ID
        require(episode.id == null) { "O episódio não pode ter um ID pré-definido." }

        validateEpisode(episode) // Validate the episode
        val savedEpisode = repository.save(episode)
        return toEpisodeResponseDTO(savedEpisode)
    }

    fun deleteEpisode(id: ObjectId) {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        repository.deleteById(id)
    }

    fun updatedEpisode(id: ObjectId, episode: Episode) : EpisodeResponseDTO {
        if (!repository.existsById(id)) {
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        validateEpisode(episode) // Validate the episode
        val serieWithId = episode.copy(id = id)
        val savedSerie = repository.save(serieWithId)
        return toEpisodeResponseDTO(savedSerie)
    }

    private fun validateEpisode(episode: Episode) {
        requireNotNull(episode.seasonId) { "O episódio precisa pertencer a uma temporada!" }
        require(episode.title.isNotBlank()) { "O episódio é necessário ter um nome válido!" }
        require(episode.duration > 0) { "A duração deve ser maior que 0!" }
        require(episode.description.isNotBlank()) { "Dê uma descrição válida para o episódio!" }
        require(episode.number > 0) { "O episódio deve ter um número válido!" }
        requireNotNull(episode.imageUrl ?: "") { "informe a URL da imagem do episódio" }
        requireNotNull(episode.videoUrl ?: "") { "O episódio precisa ter uma url!" }
    }

    fun toEpisodeResponseDTO(episode: Episode) : EpisodeResponseDTO {
        return EpisodeResponseDTO(
            id = episode.id?.toHexString() ?: "",           // ObjectId to String
            seasonId = episode.seasonId.toHexString(),      // ObjectId to String
            title = episode.title,
            duration = episode.duration,
            description = episode.description,
            number = episode.number,
            imageUrl = episode.imageUrl ?: "",
            videoUrl = episode.videoUrl ?: ""
        )
    }

}