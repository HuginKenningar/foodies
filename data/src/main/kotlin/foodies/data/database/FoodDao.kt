package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query(
        """
        SELECT food.id, name, category, unit, place, origin, milliKcal, proteinMg, carbsMg, fatMg, fiberMg,
            COALESCE(food_price.priceCents, food.priceCents) AS priceCents, pieceMg, pieceName, source, fodmapLimits
        FROM food LEFT JOIN food_price ON food_price.foodId = food.id
        """,
    )
    fun observeAll(): Flow<List<FoodEntity>>

    @Upsert
    suspend fun upsert(foods: List<FoodEntity>)

    @Query(
        """
        DELETE FROM food WHERE id = :id AND source IS NULL
            AND NOT EXISTS (SELECT 1 FROM menu_ingredient WHERE foodId = :id)
            AND NOT EXISTS (SELECT 1 FROM pantry_item WHERE foodId = :id)
            AND NOT EXISTS (SELECT 1 FROM shopping_food WHERE foodId = :id)
        """,
    )
    suspend fun deleteCustom(id: String): Int

    @Upsert
    suspend fun upsertPrice(price: FoodPriceEntity)

    @Query("DELETE FROM food_price WHERE foodId = :id")
    suspend fun deletePrice(id: String)

    @Query("SELECT version FROM catalog_state")
    suspend fun catalogVersion(): Long?

    @Upsert
    suspend fun saveCatalogState(state: CatalogStateEntity)

    @Transaction
    suspend fun replaceCatalog(foods: List<FoodEntity>, version: Long) {
        upsert(foods)
        saveCatalogState(CatalogStateEntity(id = 0, version = version))
    }
}
