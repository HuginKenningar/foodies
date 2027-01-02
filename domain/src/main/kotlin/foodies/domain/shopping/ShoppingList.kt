package foodies.domain.shopping

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.normalizeForSearch
import foodies.domain.menu.MenuCost
import foodies.domain.menu.MenuIngredient
import foodies.domain.menu.costOf
import foodies.domain.supply.Supply
import foodies.domain.supply.inOrder

data class FoodToBuy(val food: Food, val missing: Amount, val extra: Amount) {
    val amount: Amount get() = missing + extra

    val isAddedByHand: Boolean get() = extra.milligrams > 0
}

data class ShoppingNote(val id: Long, val name: String)

data class Purchase(val id: Long, val name: String, val food: Food? = null, val amount: Amount? = null)

data class ShoppingList(
    val foods: List<FoodToBuy> = emptyList(),
    val supplies: List<Supply> = emptyList(),
    val notes: List<ShoppingNote> = emptyList(),
) {
    val isEmpty: Boolean get() = foods.isEmpty() && supplies.isEmpty() && notes.isEmpty()

    val cost: MenuCost get() = costOf(foods.map { MenuIngredient(it.food, it.amount) })
}

fun foodsToBuy(missing: List<MenuIngredient>, extras: List<MenuIngredient>): List<FoodToBuy> {
    val missingByFood = missing.associateBy { it.food.id }
    val extrasByFood = extras.associateBy { it.food.id }
    return (missing + extras).map { it.food }.distinctBy { it.id }.map { food ->
        FoodToBuy(food, missingByFood.amountOf(food), extrasByFood.amountOf(food))
    }.sortedWith(compareBy({ it.food.category }, { normalizeForSearch(it.food.name) }))
}

fun suppliesToBuy(supplies: List<Supply>): List<Supply> = supplies.filter(Supply::isNeeded).inOrder()

private fun Map<*, MenuIngredient>.amountOf(food: Food) = this[food.id]?.amount ?: Amount(0)
