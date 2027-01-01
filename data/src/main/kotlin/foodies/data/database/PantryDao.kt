package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PantryDao {
    @Query("SELECT * FROM pantry_item")
    fun observeAll(): Flow<List<PantryItemEntity>>

    @Query("SELECT * FROM pantry_item WHERE id = :id")
    suspend fun item(id: Long): PantryItemEntity?

    @Upsert
    suspend fun upsert(item: PantryItemEntity)

    @Query("DELETE FROM pantry_item WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE pantry_item SET amountMg = amountMg - :amountMg WHERE id = :id")
    suspend fun take(id: Long, amountMg: Long)

    @Upsert
    suspend fun savePlan(plan: PlannedMealEntity)

    @Query("UPDATE planned_meal SET isCooked = 0 WHERE epochDay = :epochDay AND meal = :meal")
    suspend fun markUncooked(epochDay: Long, meal: String)

    @Upsert
    suspend fun saveDeductions(deductions: List<PantryDeductionEntity>)

    @Query("SELECT * FROM pantry_deduction WHERE epochDay = :epochDay AND meal = :meal")
    suspend fun deductions(epochDay: Long, meal: String): List<PantryDeductionEntity>

    @Query("DELETE FROM pantry_deduction WHERE epochDay = :epochDay AND meal = :meal")
    suspend fun deleteDeductions(epochDay: Long, meal: String)

    @Transaction
    suspend fun cook(plan: PlannedMealEntity, deductions: List<PantryDeductionEntity>) {
        savePlan(plan)
        saveDeductions(deductions)
        deductions.forEach { take(it.itemId, it.amountMg) }
    }

    @Transaction
    suspend fun undoCooking(moment: MomentColumns) {
        deductions(moment.epochDay, moment.meal).forEach { deduction ->
            val taken = deduction.toItem()
            val current = item(deduction.itemId)
            upsert(current?.copy(amountMg = current.amountMg + taken.amountMg) ?: taken)
        }
        deleteDeductions(moment.epochDay, moment.meal)
        markUncooked(moment.epochDay, moment.meal)
    }
}
