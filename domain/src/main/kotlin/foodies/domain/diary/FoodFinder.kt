package foodies.domain.diary

import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.Nutrition
import foodies.domain.food.SearchIndex

const val RECENT_LIMIT = 20

data class FoodMatch(val food: Food, val lastAmount: Amount?) {
    val nutrition: Nutrition
        get() = if (lastAmount == null) food.nutrition else food.nutrition.forAmount(lastAmount)
}

class FoodFinder(foods: List<Food>, recent: List<RecentFood>) {
    private val index = SearchIndex(foods) { it.name }
    private val recentMatches: List<FoodMatch>

    init {
        val foodsById = foods.associateBy { it.id }
        recentMatches = recent.mapNotNull { item -> foodsById[item.foodId]?.let { FoodMatch(it, item.amount) } }
    }

    fun find(query: String): List<FoodMatch> {
        if (query.isBlank()) return recentMatches
        val found = index.find(query)
        val recentFound = recentMatches.filter { it.food in found }
        val recentFoods = recentFound.map { it.food }.toSet()
        return recentFound + found.filter { it !in recentFoods }.map { FoodMatch(it, lastAmount = null) }
    }
}
