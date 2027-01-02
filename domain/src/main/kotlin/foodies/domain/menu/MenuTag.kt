package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Fodmap
import foodies.domain.food.Nutrition

private const val FULL_LIMIT = 1_000_000L
private const val MAIN_MEAL_KCAL = 500
private const val MINIMUM_PROTEIN_MILLIGRAMS_PER_KCAL = 50
private const val MINIMUM_FIBER_MILLIGRAMS_PER_KCAL = 15
private val lightMealKcal = mapOf(MealSlot.BREAKFAST to 350, MealSlot.SNACK to 200)

enum class MenuTag { LOW_FODMAP, DEFICIT }

internal fun tagsOf(menu: Menu): Set<MenuTag> = buildSet {
    if (isLowFodmap(menu.ingredients)) add(MenuTag.LOW_FODMAP)
    if (suitsDeficit(menu)) add(MenuTag.DEFICIT)
}

private fun isLowFodmap(ingredients: List<MenuIngredient>): Boolean {
    val shares = ingredients.mapNotNull { (food, amount) -> food.fodmapLimits?.mapValues { amount.shareOf(it.value) } }
    return shares.size == ingredients.size &&
        Fodmap.entries.all { fodmap -> shares.sumOf { it[fodmap] ?: 0 } <= FULL_LIMIT }
}

private fun Amount.shareOf(limit: Amount) = milligrams * FULL_LIMIT / limit.milligrams

private fun suitsDeficit(menu: Menu): Boolean {
    val maximumKcal = menu.slots.minOfOrNull { lightMealKcal[it] ?: MAIN_MEAL_KCAL } ?: return false
    return menu.nutrition.wholeKcal <= maximumKcal &&
        menu.nutrition.isFilling() &&
        menu.ingredients.none { it.food.isCustom && it.food.nutrition.milliKcal == 0L }
}

private fun Nutrition.isFilling() =
    protein.milligrams * 1_000 >= milliKcal * MINIMUM_PROTEIN_MILLIGRAMS_PER_KCAL &&
        fiber.milligrams * 1_000 >= milliKcal * MINIMUM_FIBER_MILLIGRAMS_PER_KCAL
