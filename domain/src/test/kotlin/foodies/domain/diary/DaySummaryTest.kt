package foodies.domain.diary

import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseId
import foodies.domain.exercise.ExerciseReturn
import foodies.domain.food.Amount
import foodies.domain.food.Nutrition
import foodies.domain.food.sampleFood
import foodies.domain.food.sampleNutrition
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import foodies.domain.goal.sampleBody
import foodies.domain.profile.AppMode
import foodies.domain.profile.Profile
import foodies.domain.weight.Weight
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DaySummaryTest {
    private val monday = LocalDate.of(2026, 3, 2)

    private fun goal(kcal: Int) = Goal(monday, GoalChoice.Maintenance, kcal, Macros(100, 200, 0))

    private fun summary(consumed: Double, target: Int = 1_800, returned: Int = 245) =
        DaySummary(sampleNutrition(kcal = consumed), goal(target), returned)

    @Test
    fun `AC-26-1 joins the food, the exercise and the goal of a day`() {
        val profile = Profile(AppMode.DIET, sampleBody, ExerciseReturn.HALF)
        val entry = sampleFood().toEntry(Amount.ofGrams(150.0), monday, MealSlot.LUNCH)
        val exercise = ExerciseEntry(1, monday, ExerciseId("run"), "Run", met = 8.0, Weight(70_000), 30, kcal = 240)
        fun summaryOf(profile: Profile?) =
            summaryOn(monday, listOf(entry), listOf(exercise, exercise), profile, listOf(goal(1_800)))
        assertEquals(DaySummary(entry.nutrition, goal(1_800), returnedKcal = 240), summaryOf(profile))
        assertEquals(DaySummary(entry.nutrition), summaryOf(null))
        assertEquals(DaySummary(entry.nutrition, returnedKcal = 240), summaryOf(profile.copy(body = null)))
        val minor = sampleBody.copy(birthDate = monday.minusYears(16))
        assertNull(summaryOf(profile.copy(body = minor)).goal)
    }

    @Test
    fun `compares every macro with its target`() {
        val consumed = Nutrition(kcal = 500.0, protein = 50.0, carbs = 300.0, fat = 10.0, fiber = 0.0)
        val (protein, carbs, fat) = DaySummary(consumed, goal(1_800)).macros
        assertEquals(MacroProgress(Macro.PROTEIN, consumed.protein, 100), protein)
        assertEquals(MacroProgress(Macro.CARBS, consumed.carbs, 200), carbs)
        assertEquals(MacroProgress(Macro.FAT, consumed.fat, 0), fat)
        assertEquals(listOf(0.5f, 1.5f, 1f), listOf(protein, carbs, fat).map { it.progress })
        assertEquals(listOf(0f, 0f, 0f), DaySummary(consumed).macros.map { it.progress })
    }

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
