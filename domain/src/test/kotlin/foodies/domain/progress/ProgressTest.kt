package foodies.domain.progress

import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.exercise.ExerciseEntry
import foodies.domain.exercise.ExerciseId
import foodies.domain.food.Amount
import foodies.domain.food.sampleFood
import foodies.domain.food.sampleNutrition
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.goal.sampleBody
import foodies.domain.goal.sampleToday
import foodies.domain.goal.sampleWeight
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.domain.weight.WeightHistory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProgressTest {
    private fun daysAgo(days: Int) = sampleToday.minusDays(days.toLong())

    private fun record(daysAgo: Int, kcal: Double) = DayRecord(daysAgo(daysAgo), sampleNutrition(kcal))

    private fun history(vararg kilos: Double) = WeightHistory(
        kilos.reversed().mapIndexed { index, value -> WeightEntry(daysAgo(index * 2), Weight.ofKilos(value)) },
    )

    private fun goal(choice: GoalChoice, kcal: Int, adjustment: Int = 0) =
        Goal(daysAgo(10), choice, kcal, Macros(1, 1, 1), adjustment)

    @Test
    fun `AC-23-1 averages the days with records of the window`() {
        val records = listOf(record(0, 1_700.0), record(3, 1_800.0), record(6, 1_900.0), record(7, 9_000.0))
        assertEquals(Average(sampleNutrition(1_800.0), days = 3), averageOf(records, sampleToday, days = 7))
        assertEquals(4, averageOf(records, sampleToday, days = 30)?.days)
        assertNull(averageOf(listOf(record(-1, 100.0)), sampleToday, days = 7))
    }

    @Test
    fun `AC-19-1 joins the food, the exercise and the mark of each day`() {
        val entry = sampleFood().toEntry(Amount.ofGrams(100.0), sampleToday, MealSlot.LUNCH)
        val run = ExerciseEntry(1, sampleToday, ExerciseId("run"), "Run", met = 8.0, sampleWeight, 30, kcal = 240)
        val records = dayRecords(
            listOf(entry, entry, entry.copy(date = daysAgo(1))),
            listOf(run, run, run.copy(date = daysAgo(5))),
            setOf(sampleToday, daysAgo(9)),
        )
        val expected = listOf(
            DayRecord(sampleToday, entry.nutrition + entry.nutrition, exerciseKcal = 480, isComplete = true),
            DayRecord(daysAgo(1), entry.nutrition),
        )
        assertEquals(expected, records)
    }

    @Test
    fun `the trend averages the last seven records`() {
        val trend = history(77.0, 70.0, 70.0, 70.0, 70.0, 70.0, 70.0, 63.0).trend().map { it.kilos }
        assertEquals(77.0, trend.first())
        assertEquals(73.5, trend[1])
        assertEquals(listOf(71.0, 69.0), trend.takeLast(2))
    }

    @Test
    fun `AC-22-2 points keep their real dates in order`() {
        val history = WeightHistory(listOf(WeightEntry(sampleToday, sampleWeight), WeightEntry(daysAgo(9), sampleWeight)))
        assertEquals(listOf(daysAgo(9), sampleToday), history.toPoints().map { it.date })
    }

    @Test
    fun `the forecast starts at the goal and ends on its date`() {
        val target = GoalChoice.TargetWeight(GoalType.DEFICIT, Weight(64_000), sampleToday.plusDays(20))
        val weights = WeightHistory(listOf(WeightEntry(daysAgo(12), sampleWeight), WeightEntry(sampleToday, Weight(60_000))))
        val forecast = forecastOf(goal(target, kcal = 1_666), sampleBody, weights)
        assertEquals(WeightPoint(daysAgo(10), 70.0), forecast.first())
        assertEquals(WeightPoint(sampleToday.plusDays(20), 69.0), forecast.last().let { it.copy(kilos = 69.0) })
        assertEquals(31, forecast.size)
        assertEquals(69.958, forecast[1].kilos, absoluteTolerance = 0.001)
    }

    @Test
    fun `the forecast without a date covers 90 days and uses the adjustment`() {
        val weights = WeightHistory(listOf(WeightEntry(daysAgo(10), sampleWeight)))
        val forecast = forecastOf(goal(GoalChoice.Maintenance, 1_987, adjustment = 770), sampleBody, weights)
        assertEquals(91, forecast.size)
        assertEquals(69.9, forecast[1].kilos, absoluteTolerance = 0.001)
        assertEquals(emptyList(), forecastOf(goal(GoalChoice.Maintenance, 1_987), sampleBody, WeightHistory()))
    }
}
