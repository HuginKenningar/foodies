package foodies.domain.food

import kotlin.test.Test
import kotlin.test.assertEquals

class FoodCatalogRulesTest {
    private fun problems(vararg foods: CatalogFood) = catalogProblems(foods.toList()).map { it.second }

    private fun energyProblems(kcal: Double, carbs: Double, note: String? = null) =
        problems(CatalogFood(sampleFood(nutrition = Nutrition(kcal, 0.0, carbs, 0.0, 0.0)), note))

    @Test
    fun `accepts a complete food`() {
        assertEquals(emptyList(), problems(CatalogFood(sampleFood())))
    }

    @Test
    fun `AC-27-1 rejects a food without source or price`() {
        assertEquals(listOf(FoodProblem.MISSING_SOURCE), problems(CatalogFood(sampleFood(source = null))))
        assertEquals(listOf(FoodProblem.MISSING_SOURCE), problems(CatalogFood(sampleFood(source = " "))))
        assertEquals(listOf(FoodProblem.MISSING_PRICE), problems(CatalogFood(sampleFood(price = null))))
    }

    @Test
    fun `AC-27-2 rejects energy far from its macros`() {
        assertEquals(emptyList(), energyProblems(kcal = 240.0, carbs = 50.0))
        assertEquals(listOf(FoodProblem.ENERGY_MISMATCH), energyProblems(kcal = 240.1, carbs = 50.0))
        assertEquals(emptyList(), energyProblems(kcal = 160.0, carbs = 50.0))
        assertEquals(listOf(FoodProblem.ENERGY_MISMATCH), energyProblems(kcal = 159.9, carbs = 50.0))
    }

    @Test
    fun `AC-27-2 accepts small differences and justified ones`() {
        assertEquals(emptyList(), energyProblems(kcal = 40.0, carbs = 5.0))
        assertEquals(listOf(FoodProblem.ENERGY_MISMATCH), energyProblems(kcal = 40.1, carbs = 5.0))
        assertEquals(emptyList(), energyProblems(kcal = 80.0, carbs = 2.0, note = "ethanol"))
    }

    @Test
    fun `counts protein, carbs, fat and fiber in the energy`() {
        assertEquals(4_000 + 8_000 + 27_000 + 8_000, Nutrition(0.0, 1.0, 2.0, 3.0, 4.0).milliKcalFromMacros.toInt())
    }

    @Test
    fun `rejects repeated ids and names`() {
        val repeatedName = problems(CatalogFood(sampleFood("a", "Rice")), CatalogFood(sampleFood("b", "rice")))
        assertEquals(listOf(FoodProblem.DUPLICATE, FoodProblem.DUPLICATE), repeatedName)
        val repeatedId = problems(CatalogFood(sampleFood("a", "x")), CatalogFood(sampleFood("a", "y")))
        assertEquals(listOf(FoodProblem.DUPLICATE, FoodProblem.DUPLICATE), repeatedId)
    }

    @Test
    fun `rejects more than 100 g of macros`() {
        val heavy = Nutrition(kcal = 404.0, protein = 0.0, carbs = 101.0, fat = 0.0, fiber = 0.0)
        assertEquals(listOf(FoodProblem.MACROS_OVER_100), problems(CatalogFood(sampleFood(nutrition = heavy))))
    }

    @Test
    fun `AC-54-1 rejects an empty FODMAP limit`() {
        fun problemsWith(grams: Double) =
            problems(CatalogFood(sampleFood(fodmapLimits = mapOf(Fodmap.LACTOSE to Amount.ofGrams(grams)))))
        assertEquals(listOf(FoodProblem.INVALID_LIMIT), problemsWith(0.0))
        assertEquals(emptyList(), problemsWith(0.001))
    }

    @Test
    fun `names the food with the problem`() {
        val result = catalogProblems(listOf(CatalogFood(sampleFood("a", price = null)), CatalogFood(sampleFood("b"))))
        assertEquals(listOf(FoodId("a") to FoodProblem.MISSING_PRICE), result)
    }
}
