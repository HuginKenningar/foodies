package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SupplyDao {
    @Query("SELECT * FROM supply")
    fun observeAll(): Flow<List<SupplyEntity>>

    @Upsert
    suspend fun upsert(supply: SupplyEntity)

    @Query("DELETE FROM supply WHERE id = :id")
    suspend fun delete(id: Long)

    @Transaction
    suspend fun replace(id: Long, supply: SupplyEntity) {
        if (id != supply.id) delete(id)
        upsert(supply)
    }
}
