package foodies.domain.shopping

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.menu.MenuIngredient
import foodies.domain.supply.Supply
import kotlinx.coroutines.flow.Flow

interface ShoppingRepository {
    val extras: Flow<List<MenuIngredient>>

    val notes: Flow<List<ShoppingNote>>

    val purchases: Flow<List<Purchase>>

    suspend fun add(food: Food, amount: Amount)

    suspend fun addNote(name: String)

    suspend fun removeExtra(id: FoodId)

    suspend fun removeNote(id: Long)

    suspend fun buy(food: Food, amount: Amount)

    suspend fun buy(supply: Supply)

    suspend fun buy(note: ShoppingNote)

    suspend fun undo(purchase: Purchase)

    suspend fun clearPurchases()
}
