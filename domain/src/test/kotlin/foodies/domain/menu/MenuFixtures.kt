package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.Nutrition
import foodies.domain.food.sampleFood

val sampleGrain = sampleFood("grain", nutrition = Nutrition(350.0, 10.0, 70.0, 2.0, 5.0))
val sampleOil = sampleFood("oil", nutrition = Nutrition(900.0, 0.0, 0.0, 100.0, 0.0))

fun ingredient(food: Food, grams: Double) = MenuIngredient(food, Amount.ofGrams(grams))

fun sampleMenu(
    id: String = "menu",
    name: String = id,
    slots: Set<MealSlot> = setOf(MealSlot.LUNCH),
    minutes: Int = 20,
    ingredients: List<MenuIngredient> = listOf(ingredient(sampleGrain, 100.0), ingredient(sampleOil, 10.0)),
    steps: List<String> = listOf("Cook"),
    isCustom: Boolean = false,
) = Menu(MenuId(id), name, slots, minutes, ingredients, steps, isCustom)
