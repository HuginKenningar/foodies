package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary_entry WHERE epochDay = :epochDay ORDER BY id")
    fun observeDay(epochDay: Long): Flow<List<DiaryEntryEntity>>

    @Query("SELECT * FROM diary_entry WHERE epochDay BETWEEN :first AND :last ORDER BY id")
    fun observeBetween(first: Long, last: Long): Flow<List<DiaryEntryEntity>>

    @Query("SELECT epochDay FROM diary_day")
    fun observeCompleteDays(): Flow<List<Long>>

    @Upsert
    suspend fun saveCompleteDay(day: CompleteDayEntity)

    @Query("DELETE FROM diary_day WHERE epochDay = :epochDay")
    suspend fun deleteCompleteDay(epochDay: Long)

    @Query(
        """
        SELECT foodId, amountMg FROM diary_entry
        WHERE id IN (SELECT MAX(id) FROM diary_entry GROUP BY foodId)
        ORDER BY id DESC LIMIT :limit
        """,
    )
    fun observeRecent(limit: Int): Flow<List<RecentFoodRow>>

    @Upsert
    suspend fun upsert(entries: List<DiaryEntryEntity>)

    @Query("DELETE FROM diary_entry WHERE id = :id")
    suspend fun delete(id: Long)
}
