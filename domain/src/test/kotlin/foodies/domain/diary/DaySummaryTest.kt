package foodies.domain.diary

import foodies.domain.food.sampleNutrition
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DaySummaryTest {
    private fun summary(consumed: Double, target: Int? = 1_800, returned: Int = 245) =
        DaySummary(sampleNutrition(kcal = consumed), target, returned)

    @Test
    fun `AC-12-1 shows what is left after exercise`() {
        assertEquals(845, summary(consumed = 1_200.0).remainingKcal)
    }

    @Test
    fun `AC-12-2 shows the excess as a negative remainder`() {
        assertEquals(-55, summary(consumed = 2_100.0).remainingKcal)
    }

    @Test
    fun `AC-12-4 has no remainder without a target`() {
        val summary = DaySummary(sampleNutrition(kcal = 1_200.0))
        assertNull(summary.remainingKcal)
        assertEquals(0f, summary.progress)
    }

    @Test
    fun `progress compares with target and exercise`() {
        assertEquals(0.5f, summary(consumed = 1_000.0, target = 1_800, returned = 200).progress)
        assertEquals(1f, summary(consumed = 0.0, target = 0, returned = 0).progress)
        assertEquals(2f, summary(consumed = 2.0, target = 1, returned = 0).progress)
    }

    @Test
    fun `AC-13-2 accepts today and the past but not the future`() {
        val today = LocalDate.of(2026, 3, 2)
        assertTrue(canRecordOn(today, today))
        assertTrue(canRecordOn(today.minusDays(1), today))
        assertFalse(canRecordOn(today.plusDays(1), today))
    }

    @Test
    fun `suggests the meal of the hour`() {
        val expected = mapOf(
            "00:00" to MealSlot.OTHER, "03:59" to MealSlot.OTHER,
            "04:00" to MealSlot.BREAKFAST, "11:59" to MealSlot.BREAKFAST,
            "12:00" to MealSlot.LUNCH, "16:59" to MealSlot.LUNCH,
            "17:00" to MealSlot.SNACK, "19:59" to MealSlot.SNACK,
            "20:00" to MealSlot.DINNER, "23:59" to MealSlot.DINNER,
        )
        assertEquals(expected, expected.mapValues { (time, _) -> suggestedSlot(LocalTime.parse(time)) })
    }
}
