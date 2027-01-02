package foodies.domain.food

import kotlin.test.Test
import kotlin.test.assertEquals

class NutritionTest {
    private val rice = Nutrition(kcal = 200.0, protein = 4.0, carbs = 44.0, fat = 1.0, fiber = 0.5)

    @Test
    fun `AC-14-1 adds 300 kcal for 150 g of a food with 200 kcal per 100 g`() {
        assertEquals(300, rice.forAmount(Amount.ofGrams(150.0)).wholeKcal)
    }

    @Test
    fun `scales every value with the amount`() {
        val expected = Nutrition(kcal = 50.0, protein = 1.0, carbs = 11.0, fat = 0.25, fiber = 0.125)
        assertEquals(expected, rice.forAmount(Amount.ofGrams(25.0)))
    }

    @Test
    fun `AC-14-2 adds 750 kcal for one and a half portions of 500 kcal`() {
        val dish = Nutrition(kcal = 500.0, protein = 20.0, carbs = 60.0, fat = 10.0, fiber = 6.0)
        val eaten = dish.forPortions(Portions.of(1.5))
        assertEquals(Nutrition(kcal = 750.0, protein = 30.0, carbs = 90.0, fat = 15.0, fiber = 9.0), eaten)
    }

    @Test
    fun `adds every value`() {
        val sum = rice + Nutrition(kcal = 1.0, protein = 2.0, carbs = 3.0, fat = 4.0, fiber = 5.0)
        assertEquals(Nutrition(kcal = 201.0, protein = 6.0, carbs = 47.0, fat = 5.0, fiber = 5.5), sum)
    }

    @Test
    fun `sums a list and returns zero for an empty one`() {
        assertEquals(400, listOf(rice, rice).total().wholeKcal)
        assertEquals(Nutrition.ZERO, emptyList<Nutrition>().total())
    }

    @Test
    fun `rounds only when shown`() {
        val half = Nutrition(kcal = 0.5, protein = 1.5, carbs = 2.4, fat = 2.5, fiber = 0.6)
        assertEquals(1, half.wholeKcal)
        assertEquals(listOf(2, 2, 3, 1), listOf(half.protein, half.carbs, half.fat, half.fiber).map(Mass::wholeGrams))
        assertEquals(1, (half + half).wholeKcal)
    }
}
