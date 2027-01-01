package foodies.domain.diary

import foodies.domain.food.Amount
import foodies.domain.food.FoodId
import foodies.domain.food.sampleFood
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.measureTimedValue

class FoodFinderTest {
    private val apple = sampleFood("apple", "Manzana")
    private val juice = sampleFood("juice", "Zumo de manzana")
    private val rice = sampleFood("rice", "Arroz")
    private val recent = listOf(
        RecentFood(juice.id, Amount(200)),
        RecentFood(FoodId("deleted"), Amount(1)),
        RecentFood(rice.id, Amount(80)),
    )
    private val finder = FoodFinder(listOf(apple, juice, rice), recent)

    @Test
    fun `AC-15-2 shows the recent foods with their last amount before typing`() {
        assertEquals(listOf(FoodMatch(juice, Amount(200)), FoodMatch(rice, Amount(80))), finder.find(" "))
    }

    @Test
    fun `puts recent foods before the rest`() {
        assertEquals(listOf(FoodMatch(juice, Amount(200)), FoodMatch(apple, null)), finder.find("manzana"))
    }

    @Test
    fun `gives the nutrition of the last amount or of 100 g`() {
        assertEquals(apple.nutrition, FoodMatch(apple, null).nutrition)
        assertEquals(apple.nutrition.forAmount(Amount.ofGrams(50.0)), FoodMatch(apple, Amount.ofGrams(50.0)).nutrition)
    }

    @Test
    fun `AC-50-3 finds among 2000 foods in less than 100 ms`() {
        val many = FoodFinder(List(2_000) { sampleFood("$it", "Alimento número $it") }, emptyList())
        many.find("numero")
        val (result, time) = measureTimedValue { many.find("numero 1999") }
        assertEquals(listOf("1999"), result.map { it.food.id.value })
        assertTrue(time.inWholeMilliseconds < 100, "$time")
    }
}
