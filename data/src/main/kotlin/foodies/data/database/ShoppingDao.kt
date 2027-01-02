package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_food")
    fun observeFoods(): Flow<List<ShoppingFoodEntity>>

    @Query("SELECT * FROM shopping_note ORDER BY id")
    fun observeNotes(): Flow<List<ShoppingNoteEntity>>

    @Query("SELECT * FROM shopping_purchase ORDER BY id DESC")
    fun observePurchases(): Flow<List<ShoppingPurchaseEntity>>

    @Query("SELECT amountMg FROM shopping_food WHERE foodId = :foodId")
    suspend fun extraOf(foodId: String): Long?

    @Upsert
    suspend fun saveFood(food: ShoppingFoodEntity)

    @Query("DELETE FROM shopping_food WHERE foodId = :foodId")
    suspend fun deleteFood(foodId: String)

    @Insert
    suspend fun insertNote(note: ShoppingNoteEntity)

    @Query("DELETE FROM shopping_note WHERE id = :id")
    suspend fun deleteNote(id: Long): Int

    @Insert
    suspend fun insertPantryItem(item: PantryItemEntity): Long

    @Query("DELETE FROM pantry_item WHERE id = :id")
    suspend fun deletePantryItem(id: Long)

    @Query("UPDATE supply SET stock = :stock WHERE id = :id")
    suspend fun setStock(id: Long, stock: String)

    @Insert
    suspend fun insertPurchase(purchase: ShoppingPurchaseEntity)

    @Query("SELECT * FROM shopping_purchase WHERE id = :id")
    suspend fun purchase(id: Long): ShoppingPurchaseEntity?

    @Query("DELETE FROM shopping_purchase WHERE id = :id")
    suspend fun deletePurchase(id: Long)

    @Query("DELETE FROM shopping_purchase")
    suspend fun clearPurchases()

    @Transaction
    suspend fun addFood(foodId: String, amountMg: Long) =
        saveFood(ShoppingFoodEntity(foodId, amountMg + (extraOf(foodId) ?: 0)))

    @Transaction
    suspend fun buyFood(name: String, item: PantryItemEntity) {
        val pantryItemId = insertPantryItem(item)
        val extra = extraOf(item.foodId)
        insertPurchase(
            ShoppingPurchaseEntity(
                name = name,
                foodId = item.foodId,
                amountMg = item.amountMg,
                extraMg = extra,
                pantryItemId = pantryItemId,
            ),
        )
        deleteFood(item.foodId)
    }

    @Transaction
    suspend fun buySupply(supply: SupplyEntity, newStock: String) {
        setStock(supply.id, newStock)
        insertPurchase(ShoppingPurchaseEntity(name = supply.name, supplyId = supply.id, previousStock = supply.stock))
    }

    @Transaction
    suspend fun buyNote(note: ShoppingNoteEntity) {
        if (deleteNote(note.id) > 0) insertPurchase(ShoppingPurchaseEntity(name = note.name))
    }

    @Transaction
    suspend fun undo(id: Long) {
        val purchase = purchase(id) ?: return
        deletePurchase(id)
        when {
            purchase.foodId != null -> undoFood(purchase, purchase.foodId)
            purchase.supplyId != null -> setStock(purchase.supplyId, checkNotNull(purchase.previousStock))
            else -> insertNote(ShoppingNoteEntity(id = 0, name = purchase.name))
        }
    }

    suspend fun undoFood(purchase: ShoppingPurchaseEntity, foodId: String) {
        deletePantryItem(checkNotNull(purchase.pantryItemId))
        purchase.extraMg?.let { addFood(foodId, it) }
    }
}
