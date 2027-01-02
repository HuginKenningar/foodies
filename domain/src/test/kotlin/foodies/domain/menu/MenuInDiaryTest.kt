package foodies.domain.menu

import foodies.domain.diary.DiaryEntry
import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodId
import foodies.domain.food.Nutrition
import foodies.domain.food.Portions
import foodies.domain.food.sampleFood
import foodies.domain.food.total
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MenuInDiaryTest {
    private val menu = sampleMenu(
        ingredients = listOf(ingredient(sampleFood("meal", nutrition = Nutrition(125.0, 5.0, 20.0, 3.0, 1.0)), 400.0)),
    )

    private fun Food.entry(amount: Amount): DiaryEntry = toEntry(amount, LocalDate.of(2026, 3, 2), MealSlot.LUNCH)

    private fun Food.portions(portions: Double) =
        entry(Amount.ofPieces(Portions.of(portions), checkNotNull(piece).weight))

    @Test
    fun `AC-14-2 records portions of a menu`() {
        val entry = menu.toFood().portions(1.5)
        assertEquals(750, entry.nutrition.wholeKcal)
        assertEquals(Nutrition(750.0, 30.0, 120.0, 18.0, 6.0), entry.nutrition)
        assertTrue(entry.foodId.isMenu)
        assertFalse(FoodId("rice").isMenu)
    }

    @Test
    fun `AC-16-1 turns a meal into ingredients with the same calories`() {
        val entries = listOf(
            sampleGrain.entry(Amount.ofGrams(100.0)),
            sampleOil.entry(Amount.ofGrams(20.0)),
            sampleGrain.entry(Amount.ofGrams(50.0)),
        )
        val ingredients = assertNotNull(entries.toIngredients(listOf(sampleGrain, sampleOil), emptyList()))
        assertEquals(listOf(ingredient(sampleGrain, 150.0), ingredient(sampleOil, 20.0)), ingredients)
        assertEquals(entries.map { it.nutrition }.total(), sampleMenu(ingredients = ingredients).nutrition)
    }

    @Test
    fun `AC-16-1 opens the menus of the meal`() {
        val base = sampleMenu("base")
        val ingredients = listOf(base.toFood().portions(1.5)).toIngredients(emptyList(), listOf(menu, base))
        assertEquals(listOf(ingredient(sampleGrain, 150.0), ingredient(sampleOil, 15.0)), ingredients)
    }

    @Test
    fun `does not turn a meal with a deleted food into a menu`() {
        assertNull(listOf(sampleGrain.entry(Amount.ofGrams(10.0))).toIngredients(listOf(sampleOil), listOf(menu)))
    }
}
