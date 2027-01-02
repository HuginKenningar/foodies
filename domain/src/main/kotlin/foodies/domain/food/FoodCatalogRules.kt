package foodies.domain.food

import kotlin.math.abs

const val MINIMUM_CATALOG_FOODS = 300
private const val ENERGY_TOLERANCE = 20_000L
private const val ENERGY_TOLERANCE_DIVISOR = 5

enum class FoodProblem { DUPLICATE, MISSING_SOURCE, MISSING_PRICE, ENERGY_MISMATCH, MACROS_OVER_100, INVALID_LIMIT }

data class CatalogFood(val food: Food, val energyNote: String? = null)

fun catalogProblems(foods: List<CatalogFood>): List<Pair<FoodId, FoodProblem>> {
    val ids = foods.groupingBy { it.food.id }.eachCount()
    val names = foods.groupingBy { it.food.name.lowercase() }.eachCount()
    return foods.flatMap { entry ->
        val food = entry.food
        buildList {
            if (ids.getValue(food.id) + names.getValue(food.name.lowercase()) > 2) add(FoodProblem.DUPLICATE)
            if (food.source.isNullOrBlank()) add(FoodProblem.MISSING_SOURCE)
            if (food.price == null) add(FoodProblem.MISSING_PRICE)
            if (entry.energyNote == null && !hasCoherentEnergy(food.nutrition)) add(FoodProblem.ENERGY_MISMATCH)
            if (food.nutrition.totalMass.wholeGrams > 100) add(FoodProblem.MACROS_OVER_100)
            if (food.fodmapLimits.orEmpty().values.any { it.milligrams <= 0 }) add(FoodProblem.INVALID_LIMIT)
        }.map { food.id to it }
    }
}

private fun hasCoherentEnergy(nutrition: Nutrition): Boolean {
    val expected = nutrition.milliKcalFromMacros
    val difference = abs(nutrition.milliKcal - expected)
    return difference <= ENERGY_TOLERANCE || difference <= expected / ENERGY_TOLERANCE_DIVISOR
}
