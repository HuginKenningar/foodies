package foodies.domain.food

import kotlinx.coroutines.flow.Flow

interface FoodRepository {
    val foods: Flow<List<Food>>

    suspend fun saveCustom(food: Food)

    suspend fun deleteCustom(id: FoodId): Boolean

    suspend fun changePrice(id: FoodId, price: Price)

    suspend fun resetPrice(id: FoodId)
}
