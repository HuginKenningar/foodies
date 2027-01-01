package foodies.domain.diary

import foodies.domain.food.Amount
import foodies.domain.food.FoodId
import foodies.domain.food.MeasureUnit
import foodies.domain.food.sampleFood
import foodies.domain.food.sampleNutrition
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DiaryEntryTest {
    private val monday = LocalDate.of(2026, 3, 2)
    private val entry = sampleFood("rice", "Arroz").toEntry(Amount.ofGrams(150.0), monday, MealSlot.LUNCH)

    @Test
    fun `AC-14-1 keeps the values of the food and adds 300 kcal`() {
        val expected = DiaryEntry(
            NEW_ENTRY_ID, monday, MealSlot.LUNCH, FoodId("rice"), "Arroz",
            Amount.ofGrams(150.0), MeasureUnit.GRAM, sampleNutrition(),
        )
        assertEquals(expected, entry)
        assertEquals(300, entry.nutrition.wholeKcal)
    }

    @Test
    fun `AC-17-1 copies as a new entry on another day`() {
        val copy = entry.copy(id = 7).copiedTo(monday.plusDays(1))
        assertEquals(entry.copy(date = monday.plusDays(1)), copy)
        assertEquals(MealSlot.DINNER, entry.copiedTo(monday, MealSlot.DINNER).slot)
    }

    @Test
    fun `groups the entries by meal in order`() {
        val dinner = entry.copy(slot = MealSlot.DINNER)
        val meals = listOf(dinner, entry, entry).toMeals()
        assertEquals(MealSlot.entries, meals.map(Meal::slot))
        assertEquals(listOf(0, 600, 0, 300, 0), meals.map { it.nutrition.wholeKcal })
        assertEquals(listOf(dinner), meals[3].entries)
    }
}
