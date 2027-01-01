package foodies.presentation.progress

import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.food.Amount
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightEntry
import foodies.presentation.FakeDiaryRepository
import foodies.presentation.FakeExerciseRepository
import foodies.presentation.FakeGoalRepository
import foodies.presentation.FakeProfileRepository
import foodies.presentation.FakeWeightRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.sampleBody
import foodies.presentation.sampleProfile
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProgressViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz", kcal = 200.0)
    private val diary = FakeDiaryRepository()
    private val exercises = FakeExerciseRepository()
    private val weights = FakeWeightRepository(WeightEntry(daysAgo(400), Weight(80_000)))
    private val profiles = FakeProfileRepository()
    private val goals = FakeGoalRepository()
    private val viewModel = ProgressViewModel(diary, exercises, weights, profiles, goals, sampleToday)
    private val state get() = viewModel.state.value
    private val goal = Goal(daysAgo(20), GoalChoice.Maintenance, 1_987, Macros(100, 200, 50))

    private fun daysAgo(days: Int) = sampleToday.minusDays(days.toLong())

    private suspend fun recordMonth() = repeat(28) { day ->
        weights.save(WeightEntry(daysAgo(day), Weight(70_000 + 50 * day)))
        diary.save(rice.toEntry(Amount.ofGrams(900.0), daysAgo(day), MealSlot.LUNCH))
        diary.markComplete(daysAgo(day), isComplete = true)
    }

    @Test
    fun `AC-22-1 AC-22-3 shows the weights of the period`() = observing(viewModel.state) {
        assertFalse(state.chart.hasEnoughData)
        listOf(364, 89, 30, 29, 0).forEach { weights.save(WeightEntry(daysAgo(it), Weight(70_000))) }
        val expected = mapOf(Period.MONTH to 2, Period.QUARTER to 4, Period.YEAR to 5, Period.ALL to 6)
        expected.forEach { (period, count) ->
            viewModel.choosePeriod(period)
            assertEquals(period, state.period)
            assertEquals(count, state.chart.weights.size)
            assertEquals(count, state.chart.trend.size)
            assertTrue(state.chart.hasEnoughData)
        }
    }

    @Test
    fun `AC-22-1 shows the forecast of the goal`() = observing(viewModel.state) {
        assertTrue(state.chart.forecast.isEmpty())
        goals.save(goal)
        assertEquals(daysAgo(20), state.chart.forecast.first().date)
        assertEquals(sampleToday.plusDays(10), state.chart.forecast.last().date)
        viewModel.choosePeriod(Period.ALL)
        assertEquals(91, state.chart.forecast.size)
    }

    @Test
    fun `AC-22-4 lists the same data from the newest`() = observing(viewModel.state) {
        weights.save(WeightEntry(daysAgo(25), Weight(72_000)))
        weights.save(WeightEntry(daysAgo(20), Weight(70_000)))
        goals.save(goal)
        val rows = state.chart.rows
        assertEquals(listOf(daysAgo(20), daysAgo(25)), rows.map { it.date })
        assertEquals(listOf(70.0, 72.0), rows.map { it.kilos })
        assertEquals(listOf(70.0, null), rows.map { it.forecast })
        assertEquals(state.chart.trend.last().kilos, rows.first().trend)
    }

    @Test
    fun `AC-23-1 averages 7 and 30 days`() = observing(viewModel.state) {
        assertNull(state.shortAverage)
        diary.save(rice.toEntry(Amount.ofGrams(900.0), daysAgo(1), MealSlot.LUNCH))
        diary.save(rice.toEntry(Amount.ofGrams(700.0), daysAgo(29), MealSlot.LUNCH))
        assertEquals(1_800, state.shortAverage?.consumed?.wholeKcal)
        assertEquals(1_600, state.longAverage?.consumed?.wholeKcal)
        assertEquals(2, state.longAverage?.days)
    }

    @Test
    fun `AC-11-3 changes the goal only when it is accepted`() = observing(viewModel.state) {
        goals.save(goal)
        viewModel.acceptAdjustment()
        assertNull(state.adjustment)
        recordMonth()
        assertEquals(28, state.completeDays)
        assertEquals(28, state.weightCount)
        assertEquals(2_185, state.adjustment?.observedKcal)
        assertEquals(listOf(goal), goals.goals.value)
        viewModel.acceptAdjustment()
        assertEquals(2_185, goals.goals.value.last().kcal)
        assertNull(assertNotNull(state.adjustment).proposal)
        viewModel.acceptAdjustment()
        assertEquals(2, goals.goals.value.size)
    }

    @Test
    fun `AC-08-1 does not use a goal without a valid body`() = observing(viewModel.state) {
        goals.save(goal)
        assertTrue(state.hasGoal)
        listOf(null, sampleBody.copy(birthDate = sampleToday.minusYears(16))).forEach { body ->
            profiles.save(sampleProfile.copy(body = body))
            assertFalse(state.hasGoal)
        }
        profiles.profile.value = null
        assertFalse(state.hasGoal)
    }

    @Test
    fun `uses the current day`() {
        val current = ProgressViewModel(diary, exercises, weights, profiles, goals)
        observing(current.state) { assertEquals(Period.MONTH, current.state.value.period) }
    }
}
