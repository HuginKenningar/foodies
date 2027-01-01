package foodies.domain.pantry

import foodies.domain.food.Amount
import foodies.domain.household.MealAtHome
import foodies.domain.menu.Menu
import foodies.domain.menu.MenuCost
import foodies.domain.menu.MenuIngredient
import foodies.domain.menu.costOf

const val ALMOST_MISSING = 2

data class CookableMenu(val menu: Menu, val missing: List<MenuIngredient>) {
    val isReady: Boolean get() = missing.isEmpty()
}

data class Shortage(val missing: List<MenuIngredient> = emptyList()) {
    val cost: MenuCost get() = costOf(missing)
}

fun List<PantryItem>.missingFor(ingredients: List<MenuIngredient>): List<MenuIngredient> {
    val stock = groupBy { it.food.id }.mapValues { (_, items) -> items.sumOf { it.amount.milligrams } }
    return ingredients.groupBy { it.food.id }.values.mapNotNull { same ->
        val needed = same.sumOf { it.amount.milligrams }
        val missing = needed - (stock[same.first().food.id] ?: 0)
        if (missing > 0) MenuIngredient(same.first().food, Amount(missing)) else null
    }
}

fun List<PantryItem>.cookable(menus: List<Menu>, servings: Int): List<CookableMenu> =
    menus.map { CookableMenu(it, missingFor(it.forServings(servings).ingredients)) }
        .filter { it.missing.size <= ALMOST_MISSING }
        .sortedWith(compareBy({ it.missing.size }, { it.menu.name.lowercase() }))

fun List<PantryItem>.shortageFor(meals: List<MealAtHome>): Shortage {
    val ingredients = meals.filterNot { it.isCooked }.flatMap { it.dish?.ingredients.orEmpty() }
    return Shortage(missingFor(ingredients).sortedBy { it.food.name.lowercase() })
}

fun List<PantryItem>.takenBy(ingredients: List<MenuIngredient>): List<PantryItem> {
    val needed = ingredients.groupBy { it.food.id }
    return groupBy { it.food.id }.flatMap { (food, items) ->
        var left = needed[food].orEmpty().sumOf { it.amount.milligrams }
        items.sortedWith(compareBy(nullsLast()) { it.expiresOn }).map { item ->
            val taken = minOf(left, item.amount.milligrams)
            left -= taken
            item.copy(amount = Amount(taken))
        }
    }.filterNot { it.isUsedUp }
}
