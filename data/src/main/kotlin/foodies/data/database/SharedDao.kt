package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import foodies.data.shared.SharedTables
import foodies.domain.household.DeviceId
import foodies.domain.household.SharedChanges
import foodies.domain.household.SharedRecords

private const val USED_MENU = """
    isCustom = 1 AND EXISTS (
        SELECT 1 FROM planned_meal
        WHERE menuId = menu.id OR ',' || otherDishes LIKE '%,' || menu.id || ':%'
    )
"""

@Entity(tableName = "shared_record", primaryKeys = ["kind", "id"])
data class SharedRecordEntity(
    val kind: String,
    val id: String,
    val content: String?,
    val counter: Long,
    val device: String,
)

@Dao
interface SharedDao {
    @Query("SELECT * FROM shared_record")
    suspend fun records(): List<SharedRecordEntity>

    @Upsert
    suspend fun saveRecords(records: List<SharedRecordEntity>)

    @Query(
        """
        SELECT * FROM food WHERE source IS NULL AND (
            id IN (SELECT foodId FROM pantry_item) OR id IN (SELECT foodId FROM pantry_deduction)
            OR id IN (SELECT foodId FROM shopping_food) OR id IN (SELECT foodId FROM shopping_purchase)
            OR id IN (SELECT foodId FROM menu_ingredient JOIN menu ON menu.id = menuId WHERE $USED_MENU)
        )
        """,
    )
    suspend fun usedFoods(): List<FoodEntity>

    @Transaction
    @Query("SELECT * FROM menu WHERE $USED_MENU")
    suspend fun usedMenus(): List<MenuRow>

    @Query("SELECT * FROM pantry_item")
    suspend fun pantry(): List<PantryItemEntity>

    @Query("SELECT * FROM supply")
    suspend fun supplies(): List<SupplyEntity>

    @Query("SELECT * FROM shopping_food")
    suspend fun extras(): List<ShoppingFoodEntity>

    @Query("SELECT * FROM shopping_note")
    suspend fun notes(): List<ShoppingNoteEntity>

    @Query("SELECT * FROM shopping_purchase")
    suspend fun purchases(): List<ShoppingPurchaseEntity>

    @Query("SELECT * FROM planned_meal")
    suspend fun plans(): List<PlannedMealEntity>

    @Query("SELECT * FROM pantry_deduction ORDER BY itemId")
    suspend fun deductions(): List<PantryDeductionEntity>

    @Upsert
    suspend fun save(food: FoodEntity)

    @Upsert
    suspend fun save(menu: MenuEntity)

    @Query("DELETE FROM menu_ingredient WHERE menuId = :menuId")
    suspend fun deleteIngredients(menuId: String)

    @Upsert
    suspend fun saveIngredients(ingredients: List<MenuIngredientEntity>)

    @Upsert
    suspend fun save(item: PantryItemEntity)

    @Upsert
    suspend fun save(supply: SupplyEntity)

    @Upsert
    suspend fun save(extra: ShoppingFoodEntity)

    @Upsert
    suspend fun save(note: ShoppingNoteEntity)

    @Upsert
    suspend fun save(purchase: ShoppingPurchaseEntity)

    @Upsert
    suspend fun save(plan: PlannedMealEntity)

    @Upsert
    suspend fun saveDeductions(deductions: List<PantryDeductionEntity>)

    @Query("DELETE FROM pantry_item WHERE CAST(id AS TEXT) = :id")
    suspend fun deletePantryItem(id: String)

    @Query("DELETE FROM supply WHERE CAST(id AS TEXT) = :id")
    suspend fun deleteSupply(id: String)

    @Query("DELETE FROM shopping_food WHERE foodId = :id")
    suspend fun deleteExtra(id: String)

    @Query("DELETE FROM shopping_note WHERE CAST(id AS TEXT) = :id")
    suspend fun deleteNote(id: String)

    @Query("DELETE FROM shopping_purchase WHERE CAST(id AS TEXT) = :id")
    suspend fun deletePurchase(id: String)

    @Query("DELETE FROM planned_meal WHERE epochDay || meal = :id")
    suspend fun deletePlan(id: String)

    @Query("DELETE FROM pantry_deduction WHERE epochDay || meal = :id")
    suspend fun deleteDeductions(id: String)

    @Transaction
    suspend fun update(device: DeviceId, received: SharedChanges): SharedRecords =
        SharedTables(this).update(device, received)
}
