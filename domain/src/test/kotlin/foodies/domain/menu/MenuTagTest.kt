package foodies.domain.menu

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.food.Fodmap
import foodies.domain.food.FodmapLimits
import foodies.domain.food.Nutrition
import foodies.domain.food.sampleFood
import kotlin.test.Test
import kotlin.test.assertEquals

class MenuTagTest {
    private fun limits(vararg grams: Pair<Fodmap, Double>): FodmapLimits = grams.toMap().mapValues { Amount.ofGrams(it.value) }

    private fun isLowFodmap(vararg portions: Pair<FodmapLimits?, Double>) = MenuTag.LOW_FODMAP in sampleMenu(
        ingredients = portions.map { (limits, grams) -> ingredient(sampleFood(fodmapLimits = limits), grams) },
    ).tags

    private fun suitsDeficit(
        kcal: Double,
        protein: Double = 50.0,
        fiber: Double = 20.0,
        vararg slots: MealSlot = arrayOf(MealSlot.LUNCH),
    ): Boolean {
        val food = sampleFood(nutrition = Nutrition(kcal, protein, 0.0, 0.0, fiber))
        return MenuTag.DEFICIT in sampleMenu(slots = slots.toSet(), ingredients = listOf(ingredient(food, 100.0))).tags
    }

    private fun suitsSurplus(kcal: Double, protein: Double = 60.0, fiber: Double = 20.0, vararg slots: MealSlot): Boolean {
        val food = sampleFood(nutrition = Nutrition(kcal, protein, 0.0, 0.0, fiber))
        return MenuTag.SURPLUS in sampleMenu(slots = slots.toSet(), ingredients = listOf(ingredient(food, 100.0))).tags
    }

    @Test
    fun `AC-58-1 asks for the calories of each moment`() {
        val minimums = mapOf(
            MealSlot.BREAKFAST to 500.0, MealSlot.SNACK to 300.0, MealSlot.LUNCH to 700.0, MealSlot.DINNER to 700.0,
        )
        minimums.forEach { (slot, kcal) ->
            assertEquals(true, suitsSurplus(kcal, slots = arrayOf(slot)), slot.name)
            assertEquals(false, suitsSurplus(kcal - 1, slots = arrayOf(slot)), slot.name)
        }
    }

    @Test
    fun `AC-58-1 a surplus also needs protein and fiber`() {
        assertEquals(true, suitsSurplus(800.0, protein = 30.0, fiber = 8.0, MealSlot.LUNCH))
        assertEquals(false, suitsSurplus(800.0, protein = 29.9, fiber = 8.0, MealSlot.LUNCH))
        assertEquals(false, suitsSurplus(800.0, protein = 30.0, fiber = 7.9, MealSlot.LUNCH))
    }

    @Test
    fun `AC-58-2 AC-58-3 uses the highest minimum and needs a moment`() {
        assertEquals(false, suitsSurplus(699.0, slots = arrayOf(MealSlot.SNACK, MealSlot.DINNER)))
        assertEquals(true, suitsSurplus(700.0, slots = arrayOf(MealSlot.SNACK, MealSlot.DINNER)))
        assertEquals(false, suitsSurplus(900.0))
    }

    @Test
    fun `AC-54-1 adds the share of each FODMAP separately`() {
        val tomato = limits(Fodmap.FRUCTOSE to 65.0)
        val strawberries = limits(Fodmap.FRUCTOSE to 50.0)
        val oats = limits(Fodmap.OLIGOSACCHARIDES to 30.0)
        assertEquals(true, isLowFodmap(emptyMap<Fodmap, Amount>() to 900.0))
        assertEquals(true, isLowFodmap(tomato to 65.0))
        assertEquals(false, isLowFodmap(tomato to 65.1))
        assertEquals(true, isLowFodmap(tomato to 32.5, strawberries to 25.0))
        assertEquals(false, isLowFodmap(tomato to 32.5, strawberries to 25.1))
        assertEquals(true, isLowFodmap(tomato to 65.0, oats to 30.0))
        assertEquals(false, isLowFodmap(tomato to 10.0, oats to 30.1))
    }

    @Test
    fun `AC-54-2 a food without known limits discards the menu`() {
        assertEquals(false, isLowFodmap(emptyMap<Fodmap, Amount>() to 10.0, null to 1.0))
    }

    @Test
    fun `AC-55-1 limits the calories of each moment`() {
        val limits = mapOf(
            MealSlot.BREAKFAST to 350.0, MealSlot.SNACK to 200.0, MealSlot.LUNCH to 500.0, MealSlot.DINNER to 500.0,
        )
        limits.forEach { (slot, kcal) ->
            assertEquals(true, suitsDeficit(kcal, slots = arrayOf(slot)), slot.name)
            assertEquals(false, suitsDeficit(kcal + 1, slots = arrayOf(slot)), slot.name)
        }
    }

    @Test
    fun `AC-55-1 asks for protein and fiber`() {
        assertEquals(true, suitsDeficit(400.0, protein = 20.0, fiber = 6.0))
        assertEquals(false, suitsDeficit(400.0, protein = 19.9, fiber = 6.0))
        assertEquals(false, suitsDeficit(400.0, protein = 20.0, fiber = 5.9))
    }

    @Test
    fun `AC-55-2 a menu for several moments uses the lowest limit`() {
        assertEquals(true, suitsDeficit(200.0, slots = arrayOf(MealSlot.LUNCH, MealSlot.SNACK)))
        assertEquals(false, suitsDeficit(201.0, slots = arrayOf(MealSlot.LUNCH, MealSlot.SNACK)))
    }

    @Test
    fun `AC-55-3 discards menus without moment or with own foods without calories`() {
        assertEquals(false, suitsDeficit(100.0, slots = emptyArray()))
        val filling = sampleFood(nutrition = Nutrition(100.0, 10.0, 0.0, 0.0, 5.0), source = null)
        val empty = Nutrition.ZERO
        fun tagsWith(source: String?) = sampleMenu(
            ingredients = listOf(ingredient(filling, 100.0), ingredient(sampleFood(nutrition = empty, source = source), 10.0)),
        ).tags
        assertEquals(setOf(MenuTag.DEFICIT), tagsWith("sample"))
        assertEquals(emptySet(), tagsWith(null))
    }
}
