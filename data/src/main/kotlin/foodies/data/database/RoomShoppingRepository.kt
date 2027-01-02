package foodies.data.database

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.food.FoodRepository
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.shopping.Purchase
import foodies.domain.shopping.ShoppingNote
import foodies.domain.shopping.ShoppingRepository
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomShoppingRepository(private val dao: ShoppingDao, foods: FoodRepository) : ShoppingRepository {
    private val foodsById = foods.foods.map { all -> all.associateBy { it.id.value } }

    override val extras: Flow<List<MenuIngredient>> = combine(dao.observeFoods(), foodsById) { rows, foods ->
        rows.mapNotNull { row -> foods[row.foodId]?.let { MenuIngredient(it, Amount(row.amountMg)) } }
    }

    override val notes: Flow<List<ShoppingNote>> =
        dao.observeNotes().map { rows -> rows.map { ShoppingNote(it.id, it.name) } }

    override val purchases: Flow<List<Purchase>> =
        combine(dao.observePurchases(), foodsById) { rows, foods -> rows.map { it.toPurchase(foods) } }

    override suspend fun add(food: Food, amount: Amount) = dao.addFood(food.id.value, amount.milligrams)

    override suspend fun addNote(name: String) = dao.insertNote(ShoppingNoteEntity(id = 0, name = name))

    override suspend fun removeExtra(id: FoodId) = dao.deleteFood(id.value)

    override suspend fun removeNote(id: Long) {
        dao.deleteNote(id)
    }

    override suspend fun buy(food: Food, amount: Amount) =
        dao.buyFood(food.name, PantryItem(NEW_ITEM_ID, food, amount).toEntity())

    override suspend fun buy(supply: Supply) = dao.buySupply(supply.toEntity(), Stock.ENOUGH.name)

    override suspend fun buy(note: ShoppingNote) = dao.buyNote(ShoppingNoteEntity(note.id, note.name))

    override suspend fun undo(purchase: Purchase) = dao.undo(purchase.id)

    override suspend fun clearPurchases() = dao.clearPurchases()
}
