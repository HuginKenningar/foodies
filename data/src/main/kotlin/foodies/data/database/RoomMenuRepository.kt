package foodies.data.database

import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

class RoomMenuRepository(private val dao: MenuDao, foods: FoodRepository) : MenuRepository {
    override val menus: Flow<List<Menu>> = combine(dao.observeAll(), foods.foods, ::join).flowOn(Dispatchers.Default)

    override suspend fun saveCustom(menu: Menu) = dao.save(listOf(menu.toRow()))

    override suspend fun deleteCustom(id: MenuId) = dao.deleteCustom(id.value)

    private fun join(rows: List<MenuRow>, foods: List<Food>): List<Menu> {
        val foodsById = foods.associateBy { it.id.value }
        return rows.filter { row -> row.ingredients.all { it.foodId in foodsById } }.map { it.toMenu(foodsById) }
    }
}
