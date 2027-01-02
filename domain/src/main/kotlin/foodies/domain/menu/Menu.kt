package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodOrigin
import foodies.domain.food.Nutrition
import foodies.domain.food.Portions
import foodies.domain.food.total

@JvmInline
value class MenuId(val value: String)

enum class Diet { MEAT, FISH, VEGETARIAN, VEGAN }

data class MenuIngredient(val food: Food, val amount: Amount)

data class Menu(
    val id: MenuId,
    val name: String,
    val slots: Set<MealSlot>,
    val minutes: Int,
    val ingredients: List<MenuIngredient>,
    val steps: List<String>,
    val isCustom: Boolean,
) {
    val nutrition: Nutrition = ingredients.map { it.food.nutrition.forAmount(it.amount) }.total()

    val cost: MenuCost = costOf(ingredients)

    val diet: Diet = dietOf(ingredients.map { it.food.origin })

    val tags: Set<MenuTag> = tagsOf(this)

    val weight: Amount = ingredients.fold(Amount(0)) { total, ingredient -> total + ingredient.amount }

    fun forServings(servings: Int) = forPortions(Portions.of(servings.toDouble()))

    fun forPortions(portions: Portions) =
        copy(ingredients = ingredients.map { it.copy(amount = it.amount.times(portions)) })
}

private fun dietOf(origins: List<FoodOrigin>): Diet = when {
    FoodOrigin.MEAT in origins -> Diet.MEAT
    FoodOrigin.FISH in origins -> Diet.FISH
    FoodOrigin.ANIMAL in origins -> Diet.VEGETARIAN
    else -> Diet.VEGAN
}
