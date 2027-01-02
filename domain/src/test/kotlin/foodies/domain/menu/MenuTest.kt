package foodies.domain.menu

import foodies.domain.food.Amount
import foodies.domain.food.FoodOrigin
import foodies.domain.food.Price
import foodies.domain.food.sampleFood
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuTest {
    private fun dietOf(vararg origins: FoodOrigin) =
        sampleMenu(ingredients = origins.map { ingredient(sampleFood(origin = it), 10.0) }).diet

    @Test
    fun `AC-31-1 adds the calories of its ingredients`() {
        val menu = sampleMenu()
        assertEquals(440, menu.nutrition.wholeKcal)
        assertEquals(12_000, menu.nutrition.fat.milligrams)
        assertEquals(Amount.ofGrams(110.0), menu.weight)
    }

    @Test
    fun `AC-31-2 scales amounts, calories and cost with the servings`() {
        val menu = sampleMenu().forServings(4)
        assertEquals(listOf(400.0, 40.0), menu.ingredients.map { it.amount.grams })
        assertEquals(1_760, menu.nutrition.wholeKcal)
        assertEquals(44, menu.cost.cents)
    }

    @Test
    fun `AC-28-3 marks the cost as incomplete when a price is missing`() {
        val free = ingredient(sampleFood("free", price = null), 50.0)
        val paid = ingredient(sampleFood("paid", price = Price(1_000)), 250.0)
        assertEquals(MenuCost(250_000, isComplete = false), sampleMenu(ingredients = listOf(free, paid)).cost)
        assertEquals(MenuCost(250_000, isComplete = true), sampleMenu(ingredients = listOf(paid)).cost)
    }

    @Test
    fun `AC-34-1 classifies the diet by its ingredients`() {
        assertEquals(Diet.FISH, dietOf(FoodOrigin.PLANT, FoodOrigin.FISH, FoodOrigin.ANIMAL))
        assertEquals(Diet.MEAT, dietOf(FoodOrigin.FISH, FoodOrigin.MEAT))
        assertEquals(Diet.VEGETARIAN, dietOf(FoodOrigin.PLANT, FoodOrigin.ANIMAL))
        assertEquals(Diet.VEGAN, dietOf(FoodOrigin.PLANT))
    }
}
