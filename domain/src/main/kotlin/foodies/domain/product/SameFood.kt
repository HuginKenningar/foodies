package foodies.domain.product

import foodies.domain.food.Food
import foodies.domain.food.Nutrition
import foodies.domain.food.normalizeForSearch
import kotlin.math.abs

private const val SHORTEST_WORD = 3
private const val FARTHEST_MILLIGRAMS = 30_000L
private val separators = Regex("[^a-z0-9]+")

fun sameFood(label: ProductLabel, foods: List<Food>): Food? {
    val product = wordsOf(label.name)
    val facts = label.toDraft().nutritionOrNull()
    return foods.filter { it.unit == label.unit }
        .map { Candidate(it, wordsOf(it.name), product, facts) }
        .filter { it.isFirst && it.isAlike }
        .minWithOrNull(compareBy({ -it.shared }, Candidate::distance, { it.food.name }))
        ?.food
}

private class Candidate(val food: Food, words: List<String>, product: List<String>, facts: Nutrition?) {
    val isFirst = product.isNotEmpty() && product.first() == words.firstOrNull()
    val shared = words.count(product::contains)
    val distance = if (facts == null) 0 else facts.distanceTo(food.nutrition)
    val isAlike = if (facts == null) shared == words.size else distance <= FARTHEST_MILLIGRAMS
}

private fun Nutrition.distanceTo(other: Nutrition) = abs(protein.milligrams - other.protein.milligrams) +
    abs(carbs.milligrams - other.carbs.milligrams) + abs(fat.milligrams - other.fat.milligrams)

private fun wordsOf(name: String): List<String> = normalizeForSearch(name).split(separators)
    .filter { it.length >= SHORTEST_WORD }
    .map { it.removeSuffix("s") }
