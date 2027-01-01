package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightHistory
import foodies.domain.weight.WeightRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "weight_entry")
data class WeightEntity(@PrimaryKey val epochDay: Long, val grams: Int)

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_entry ORDER BY epochDay")
    fun observeAll(): Flow<List<WeightEntity>>

    @Upsert
    suspend fun upsert(entry: WeightEntity)

    @Query("DELETE FROM weight_entry WHERE epochDay = :epochDay")
    suspend fun delete(epochDay: Long)
}

class RoomWeightRepository(private val dao: WeightDao) : WeightRepository {
    override val history: Flow<WeightHistory> = dao.observeAll().map { rows ->
        WeightHistory(rows.map { WeightEntry(LocalDate.ofEpochDay(it.epochDay), Weight(it.grams)) })
    }

    override suspend fun save(entry: WeightEntry) =
        dao.upsert(WeightEntity(entry.date.toEpochDay(), entry.weight.grams))

    override suspend fun delete(date: LocalDate) = dao.delete(date.toEpochDay())
}
