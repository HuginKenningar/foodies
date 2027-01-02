package foodies.presentation

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.NEW_ITEM_ID
import foodies.domain.pantry.PantryItem
import foodies.domain.shopping.Purchase
import foodies.domain.shopping.ShoppingNote
import foodies.domain.shopping.ShoppingRepository
import foodies.domain.supply.NEW_SUPPLY_ID
import foodies.domain.supply.Stock
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplyRepository
import foodies.domain.supply.SupplySuggestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeSupplyRepository(vararg suggestions: SupplySuggestion) : SupplyRepository {
    override val supplies = MutableStateFlow(emptyList<Supply>())
    override val suggestions = MutableStateFlow(suggestions.toList())

    override suspend fun save(supply: Supply) = supplies.update { all ->
        val saved = if (supply.id == NEW_SUPPLY_ID) supply.copy(id = all.size + 1L) else supply
        all.filter { it.id != saved.id } + saved
    }

    override suspend fun delete(id: Long) = supplies.update { all -> all.filter { it.id != id } }
}

class FakeShoppingRepository(
    private val pantry: FakePantryRepository,
    private val supplies: FakeSupplyRepository,
) : ShoppingRepository {
    override val extras = MutableStateFlow(emptyList<MenuIngredient>())
    override val notes = MutableStateFlow(emptyList<ShoppingNote>())
    override val purchases = MutableStateFlow(emptyList<Purchase>())

    override suspend fun add(food: Food, amount: Amount) = extras.update { it + MenuIngredient(food, amount) }

    override suspend fun addNote(name: String) = notes.update { it + ShoppingNote(it.size + 1L, name) }

    override suspend fun removeExtra(id: FoodId) = extras.update { all -> all.filter { it.food.id != id } }

    override suspend fun removeNote(id: Long) = notes.update { all -> all.filter { it.id != id } }

    override suspend fun buy(food: Food, amount: Amount) {
        pantry.save(PantryItem(NEW_ITEM_ID, food, amount))
        removeExtra(food.id)
        record(food.name, food, amount)
    }

    override suspend fun buy(supply: Supply) {
        supplies.save(supply.copy(stock = Stock.ENOUGH))
        record(supply.name)
    }

    override suspend fun buy(note: ShoppingNote) {
        removeNote(note.id)
        record(note.name)
    }

    override suspend fun undo(purchase: Purchase) = purchases.update { it - purchase }

    override suspend fun clearPurchases() {
        purchases.value = emptyList()
    }

    private fun record(name: String, food: Food? = null, amount: Amount? = null) =
        purchases.update { it + Purchase(it.size + 1L, name, food, amount) }
}
