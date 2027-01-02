package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "backup_state")
data class BackupStateEntity(@PrimaryKey val id: Int, val epochDay: Long)

@Dao
interface BackupDao {
    @Query("SELECT epochDay FROM backup_state")
    fun observeLast(): Flow<Long?>

    @Upsert
    suspend fun save(state: BackupStateEntity)
}
