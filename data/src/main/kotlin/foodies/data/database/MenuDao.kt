package foodies.data.database

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {
    @Transaction
    @Query("SELECT * FROM menu")
    fun observeAll(): Flow<List<MenuRow>>

    @Upsert
    suspend fun upsertMenus(menus: List<MenuEntity>)

    @Upsert
    suspend fun upsertIngredients(ingredients: List<MenuIngredientEntity>)

    @Query("DELETE FROM menu_ingredient WHERE menuId = :menuId")
    suspend fun deleteIngredients(menuId: String)

    @Query("DELETE FROM menu WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustom(id: String)

    @Transaction
    suspend fun save(rows: List<MenuRow>) {
        rows.forEach { deleteIngredients(it.menu.id) }
        upsertMenus(rows.map { it.menu })
        upsertIngredients(rows.flatMap { it.ingredients })
    }
}
