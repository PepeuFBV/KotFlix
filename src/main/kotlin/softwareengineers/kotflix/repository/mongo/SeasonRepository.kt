package softwareengineers.kotflix.repository.mongo

import org.bson.types.ObjectId
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository
import softwareengineers.kotflix.model.entity.mongo.Season
import java.util.*

@Repository
interface SeasonRepository : MongoRepository<Season, ObjectId> {

    fun findBySerieIdAndNumber(seriesId: ObjectId, number: Int): Optional<Season>

    @Query("{ 'title' : { \$regex: ?0, \$options: 'i' } }")
    fun findByTitleContains(title: String): List<Season>

    fun findBySerieId(serieId: ObjectId): List<Season>
}