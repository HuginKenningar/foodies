package foodies.domain.menu

import foodies.domain.food.toWhole

private const val MILLIGRAMS_TO_MILLICENTS = 1_000L

data class MenuCost(val milliCents: Long, val isComplete: Boolean) {
    val cents: Int get() = milliCents.toWhole()
}

internal fun costOf(ingredients: List<MenuIngredient>) = MenuCost(
    milliCents = ingredients.sumOf { (food, amount) ->
        if (food.price == null) 0 else food.price.centsPerKilo * amount.milligrams / MILLIGRAMS_TO_MILLICENTS
    },
    isComplete = ingredients.all { it.food.price != null },
)
