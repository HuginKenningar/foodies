package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercise")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Upsert
    suspend fun upsert(exercises: List<ExerciseEntity>)

    @Query("DELETE FROM exercise WHERE id = :id AND source IS NULL")
    suspend fun deleteCustom(id: String)

    @Query("SELECT * FROM exercise_entry WHERE epochDay = :epochDay ORDER BY id")
    fun observeDay(epochDay: Long): Flow<List<ExerciseEntryEntity>>

    @Query("SELECT * FROM exercise_entry WHERE epochDay BETWEEN :first AND :last ORDER BY id")
    fun observeBetween(first: Long, last: Long): Flow<List<ExerciseEntryEntity>>

    @Upsert
    suspend fun upsertEntry(entry: ExerciseEntryEntity)

    @Query("DELETE FROM exercise_entry WHERE id = :id")
    suspend fun deleteEntry(id: Long)
}
