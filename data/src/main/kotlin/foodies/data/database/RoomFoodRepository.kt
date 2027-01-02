package foodies.data.database

import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.food.FoodRepository
import foodies.domain.food.Price
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomFoodRepository(private val dao: FoodDao) : FoodRepository {
    override val foods: Flow<List<Food>> = dao.observeAll().map { foods -> foods.map(FoodEntity::toFood) }

    override suspend fun saveCustom(food: Food) = dao.upsert(listOf(food.copy(source = null).toEntity()))

    override suspend fun deleteCustom(id: FoodId): Boolean = dao.deleteCustom(id.value) > 0

    override suspend fun changePrice(id: FoodId, price: Price) =
        dao.upsertPrice(FoodPriceEntity(id.value, price.centsPerKilo))

    override suspend fun resetPrice(id: FoodId) = dao.deletePrice(id.value)
}
