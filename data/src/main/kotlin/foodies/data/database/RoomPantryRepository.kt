package foodies.data.database

import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.household.MealAtHome
import foodies.domain.household.MealMoment
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.pantry.PantryRepository
import foodies.domain.pantry.takenBy
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class RoomPantryRepository(private val dao: PantryDao, foods: FoodRepository) : PantryRepository {
    override val items: Flow<List<PantryItem>> = combine(dao.observeAll(), foods.foods, ::join)

    override suspend fun save(item: PantryItem) {
        val saved = item.toEntity()
        dao.upsert(if (item.id == NEW_ITEM_ID) saved.copy(id = newId()) else saved)
    }

    override suspend fun delete(id: Long) = dao.delete(id)

    override suspend fun cook(meal: MealAtHome) {
        val taken = items.first().takenBy(meal.ingredients)
        dao.cook(meal.plan.copy(isCooked = true).toEntity(), taken.map { it.toDeduction(meal.moment) })
    }

    override suspend fun undoCooking(moment: MealMoment) = dao.undoCooking(moment.toColumns())

    private fun join(rows: List<PantryItemEntity>, foods: List<Food>): List<PantryItem> {
        val foodsById = foods.associateBy { it.id.value }
        return rows.mapNotNull { row -> foodsById[row.foodId]?.let(row::toItem) }
    }
}
