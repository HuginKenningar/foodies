package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile")
    fun observeProfile(): Flow<ProfileEntity?>

    @Upsert
    suspend fun upsert(profile: ProfileEntity)

    @Query("SELECT * FROM goal ORDER BY validFromEpochDay")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Upsert
    suspend fun upsert(goal: GoalEntity)
}
