package foodies.presentation.home

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.SearchIndex
import foodies.domain.food.toText
import foodies.domain.shopping.FoodToBuy
import foodies.domain.shopping.Purchase
import foodies.domain.shopping.ShoppingList
import foodies.domain.supply.Supply
import foodies.domain.supply.SupplySuggestion
import foodies.domain.supply.Stock
import foodies.domain.supply.missingFrom

data class ShoppingEditor(val food: Food, val line: FoodToBuy? = null, val amount: String = "") {
    val parsed: Amount? get() = Amount.parse(amount)
}

data class ShoppingMatches(val foods: List<Food> = emptyList(), val supplies: List<Supply> = emptyList())

data class ShoppingState(
    val list: ShoppingList = ShoppingList(),
    val purchases: List<Purchase> = emptyList(),
    val query: String? = null,
    val matches: ShoppingMatches = ShoppingMatches(),
    val editor: ShoppingEditor? = null,
) {
    val canAddNote: Boolean get() = !query.isNullOrBlank()
}

internal data class ShoppingInput(val query: String? = null, val editor: ShoppingEditor? = null)

internal class ShoppingSearch(foods: List<Food>, supplies: List<Supply>, suggestions: List<SupplySuggestion>) {
    private val foods = SearchIndex(foods, Food::name)
    private val supplies = SearchIndex(
        supplies.filterNot(Supply::isNeeded) + suggestions.missingFrom(supplies).map { it.toSupply(Stock.OUT) },
        Supply::name,
    )

    fun find(query: String?): ShoppingMatches =
        if (query == null) ShoppingMatches() else ShoppingMatches(foods.find(query), supplies.find(query))
}

internal fun FoodToBuy.toEditor() = ShoppingEditor(food, this, amount.toText())
