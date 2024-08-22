package softwareengineers.kotflix.service

// importes
//---------------------------------------------------------------------------------------------------------

import org.bson.types.ObjectId
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Service
import softwareengineers.kotflix.model.dto.EpisodeResponseDTO
import softwareengineers.kotflix.model.entity.mongo.Episode
import softwareengineers.kotflix.repository.mongo.EpisodeRepository

//---------------------------------------------------------------------------------------------------------

@Service
class EpisodeService @Autowired constructor(
    private val repository: EpisodeRepository
) {
    fun findEpisodesByTitle(title: String) : List<EpisodeResponseDTO> { // Retorna um ou mais episódios pelo título
        require(title.isNotBlank()) { "O título do episódio não pode estar em branco." }
        val episodes = repository.findByTitleContains(title)
        return episodes.map { toEpisodeResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun findEpisodesByNumber(seasonId: ObjectId, number: Int) : EpisodeResponseDTO? { // Retorna um episódio pelo número
        require(number > 0) { "O número do episódio deve ser maior que 0." }
        val optionalEpisodes = repository.findBySeasonIdAndNumber(seasonId, number)
        return optionalEpisodes.map { toEpisodeResponseDTO(it) }.orElse(null)
    }

    //---------------------------------------------------------------------------------------------------------

    fun findEpisodeById(id: ObjectId) : EpisodeResponseDTO? { // id é uma string
        return repository.findById(id) // findById retorna um Optional<Episode>
            .map { toEpisodeResponseDTO(it) } // Se o Optional não for vazio, mapeia o objeto para um EpisodeResponseDTO
            .orElse(null) // Se o Optional for vazio, retorna null
    }

    //---------------------------------------------------------------------------------------------------------

    fun findAllEpisodes(seasonId: ObjectId) : List<EpisodeResponseDTO> { // Retorna todos os episódios de uma temporada
        val episodes = repository.findBySeasonId(seasonId)

        if (episodes.isEmpty()) { // Se a lista de episódios estiver vazia
            throw IllegalArgumentException("Nenhum episódio encontrado para a temporada com ID $seasonId.")
        }

        return episodes.map { toEpisodeResponseDTO(it) }
    }

    //---------------------------------------------------------------------------------------------------------

    fun saveEpisode(episode: Episode) : EpisodeResponseDTO {
        // não pode ter um ID pré-definido
        require(episode.id == null) { "O episódio não pode ter um ID pré-definido." }

        validateEpisode(episode) // valida o episódio
        val savedEpisode = repository.save(episode) // salva o episódio
        return toEpisodeResponseDTO(savedEpisode) // converte o episódio salvo para um EpisodeResponseDTO
    }

    //---------------------------------------------------------------------------------------------------------

    fun deleteEpisode(id: ObjectId) {
        if (!repository.existsById(id)) { // se o episódio não existir
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        repository.deleteById(id) // deleta o episódio
    }

    //---------------------------------------------------------------------------------------------------------

    fun updatedEpisode(id: ObjectId, episode: Episode) : EpisodeResponseDTO {
        if (!repository.existsById(id)) { // Verifica se a série com o ID fornecido existe
            throw IllegalArgumentException("Serie com ID $id não encontrado.")
        }
        validateEpisode(episode) // Valida a série atualizada
        val serieWithId = episode.copy(id = id)  // Copia a série atualizada e adiciona o ID
        val savedSerie = repository.save(serieWithId) // Salva a série atualizada
        return toEpisodeResponseDTO(savedSerie) // Converte a série salva para um SerieResponseDTO
    }

    //---------------------------------------------------------------------------------------------------------

    private fun validateEpisode(episode: Episode) {
        requireNotNull(episode.seasonId) { "O episódio precisa pertencer a uma temporada!" }
        require(episode.title.isNotBlank()) { "O episódio é necessário ter um nome válido!" }
        require(episode.duration > 0) { "A duração deve ser maior que 0!" }
        require(episode.description.isNotBlank()) { "Dê uma descrição válida para o episódio!" }
        require(episode.number > 0) { "O episódio deve ter um número válido!" }
        requireNotNull(episode.imageUrl ?: "") { "informe a URL da imagem do episódio" }
        requireNotNull(episode.videoUrl ?: "") { "O episódio precisa ter uma url!" }
    }

    //---------------------------------------------------------------------------------------------------------

    fun toEpisodeResponseDTO(episode: Episode) : EpisodeResponseDTO {
        return EpisodeResponseDTO(
            id = episode.id?.toHexString() ?: "",           // toHexString() converte o ObjectId para uma string
            seasonId = episode.seasonId.toHexString(),      // toHexString() converte o ObjectId para uma string
            title = episode.title,                          // título do episódio
            duration = episode.duration,                    // duração do episódio
            description = episode.description,              // descrição do episódio
            number = episode.number,                        // número do episódio
            imageUrl = episode.imageUrl ?: "",              // URL da imagem do episódio
            videoUrl = episode.videoUrl ?: ""               // URL do vídeo do episódio
        )
    }
}