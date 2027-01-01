package foodies.domain.product

import foodies.domain.food.Food
import foodies.domain.food.normalizeForSearch

private const val MAX_SUGGESTIONS = 3
private const val SHORTEST_WORD = 3
private val separators = Regex("[^a-z0-9]+")

fun suggestFoods(productName: String, foods: List<Food>): List<Food> {
    val product = wordsOf(productName)
    return foods.map { Candidate(it, wordsOf(it.name), product) }
        .filter { it.position >= 0 }
        .sortedWith(compareBy(Candidate::position, { -it.shared }, Candidate::unshared, { it.food.name }))
        .take(MAX_SUGGESTIONS)
        .map { it.food }
}

private class Candidate(val food: Food, words: List<String>, product: List<String>) {
    val position = product.indexOf(words.firstOrNull())
    val shared = words.count(product::contains)
    val unshared = words.size - shared
}

private fun wordsOf(name: String): List<String> = normalizeForSearch(name).split(separators)
    .filter { it.length >= SHORTEST_WORD }
    .map { it.removeSuffix("s") }
