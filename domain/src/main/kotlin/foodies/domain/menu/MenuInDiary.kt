package foodies.domain.menu

import foodies.domain.diary.DiaryEntry
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodCategory
import foodies.domain.food.FoodId
import foodies.domain.food.FoodOrigin
import foodies.domain.food.Mass
import foodies.domain.food.MeasureUnit
import foodies.domain.food.Nutrition
import foodies.domain.food.Piece
import foodies.domain.food.StoragePlace
import foodies.domain.food.divideRounded

private const val PREFIX = "menu:"
private const val MILLIGRAMS_IN_100_GRAMS = 100_000L

val FoodId.isMenu: Boolean get() = value.startsWith(PREFIX)

val MenuId.asFood: FoodId get() = FoodId(PREFIX + value)

fun Menu.toFood() = Food(
    id = id.asFood,
    name = name,
    category = FoodCategory.PREPARED,
    unit = MeasureUnit.GRAM,
    place = StoragePlace.FRIDGE,
    origin = FoodOrigin.PLANT,
    nutrition = nutrition.per100Grams(weight),
    price = null,
    piece = Piece(weight),
    source = null,
)

fun List<DiaryEntry>.toIngredients(foods: List<Food>, menus: List<Menu>): List<MenuIngredient>? {
    val foodsById = foods.associateBy { it.id }
    val menusById = menus.associateBy { it.id.asFood }
    val ingredients = map { entry ->
        val food = foodsById[entry.foodId]
        val menu = menusById[entry.foodId]
        when {
            food != null -> listOf(MenuIngredient(food, entry.amount))
            menu != null -> menu.ingredientsIn(entry.amount)
            else -> return null
        }
    }.flatten()
    return ingredients.groupBy { it.food }.map { (food, same) ->
        MenuIngredient(food, same.map { it.amount }.reduce(Amount::plus))
    }
}

private fun Menu.ingredientsIn(amount: Amount) = ingredients.map {
    it.copy(amount = Amount(divideRounded(it.amount.milligrams * amount.milligrams, weight.milligrams)))
}

private fun Nutrition.per100Grams(weight: Amount): Nutrition {
    fun scale(value: Long) = divideRounded(value * MILLIGRAMS_IN_100_GRAMS, weight.milligrams)
    return Nutrition(
        milliKcal = scale(milliKcal),
        protein = Mass(scale(protein.milligrams)),
        carbs = Mass(scale(carbs.milligrams)),
        fat = Mass(scale(fat.milligrams)),
        fiber = Mass(scale(fiber.milligrams)),
    )
}
