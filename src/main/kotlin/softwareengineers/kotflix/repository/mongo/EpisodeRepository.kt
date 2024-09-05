package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.mongo.Episode
import java.util.Optional

@Repository
interface EpisodeRepository : MongoRepository<Episode, ObjectId> {

    fun findBySeasonIdAndNumber(seasonId: ObjectId, number: Int): Optional<Episode>

    @Query("{ 'title' : { \$regex: ?0, \$options: 'i' } }")
    fun findByTitleContains(name: String): List<Episode>

    fun findBySeasonId(seasonId: ObjectId): List<Episode>
}