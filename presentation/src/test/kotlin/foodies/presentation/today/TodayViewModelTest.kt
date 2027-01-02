package foodies.presentation.today

import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.exercise.Exercise
import foodies.domain.exercise.ExerciseId
import foodies.domain.exercise.ExerciseReturn
import foodies.domain.exercise.toEntry
import foodies.domain.food.Amount
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import foodies.domain.weight.Weight
import foodies.presentation.FakeDiaryRepository
import foodies.presentation.FakeExerciseRepository
import foodies.presentation.FakeGoalRepository
import foodies.presentation.FakeProfileRepository
import foodies.presentation.FakeWeightRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.sampleBody
import foodies.presentation.sampleProfile
import foodies.presentation.sampleWeight
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TodayViewModelTest : ViewModelTest() {
    private var today = LocalDate.of(2026, 3, 2)
    private val diary = FakeDiaryRepository()
    private val exercises = FakeExerciseRepository()
    private val profiles = FakeProfileRepository()
    private val goals = FakeGoalRepository()
    private val viewModel =
        TodayViewModel(diary, exercises, FakeWeightRepository(), profiles, goals) { today }
    private val state get() = viewModel.state.value
    private val breakfast get() = state.meals.first().entries

    private suspend fun eat(grams: Double = 150.0, date: LocalDate = today) =
        diary.save(food("rice", "Arroz").toEntry(Amount.ofGrams(grams), date, MealSlot.BREAKFAST))

    @Test
    fun `AC-12-3 updates the totals when an entry changes`() = observing(viewModel.state) {
        assertEquals(0, state.summary.consumed.wholeKcal)
        eat()
        assertEquals(300, state.summary.consumed.wholeKcal)
        viewModel.edit(breakfast.single())
        viewModel.changeAmount("50")
        viewModel.saveEdited()
        assertEquals(100, state.summary.consumed.wholeKcal)
        assertNull(state.editing)
        viewModel.edit(breakfast.single())
        viewModel.deleteEdited()
        assertEquals(0, state.summary.consumed.wholeKcal)
    }

    @Test
    fun `AC-13-2 moves to past days but not to the future`() = observing(viewModel.state) {
        assertFalse(state.canGoForward)
        viewModel.nextDay()
        assertEquals(today, state.date)
        eat(date = today.minusDays(1))
        viewModel.previousDay()
        assertEquals(300, state.summary.consumed.wholeKcal)
        assertTrue(state.canGoForward)
        viewModel.nextDay()
        assertEquals(today, state.date)
        viewModel.goTo(today.minusDays(40))
        assertEquals(today.minusDays(40), state.date)
        viewModel.goTo(today.plusDays(1))
        assertEquals(today.minusDays(40), state.date)
    }

    @Test
    fun `follows the calendar only while showing today`() = observing(viewModel.state) {
        today = today.plusDays(1)
        viewModel.refreshToday()
        assertEquals(today, state.date)
        viewModel.previousDay()
        today = today.plusDays(1)
        viewModel.refreshToday()
        assertEquals(today.minusDays(2), state.date)
        assertEquals(today, state.today)
    }

    @Test
    fun `AC-13-1 AC-26-1 compares each day with its goal and its exercise`() = observing(viewModel.state) {
        val run = Exercise(ExerciseId("run"), "Correr", met = 8.0)
        goals.save(Goal(today, GoalChoice.Maintenance, 1_800, Macros(100, 200, 50)))
        goals.save(Goal(today.minusDays(5), GoalChoice.Maintenance, 2_000, Macros(100, 200, 50)))
        exercises.saveEntry(run.toEntry(today, Weight(70_000), minutes = 30))
        eat()
        assertEquals(1_800 + 245 - 300, state.summary.remainingKcal)
        assertEquals(listOf("Correr"), state.exercises.map { it.name })
        profiles.save(sampleProfile.copy(exerciseReturn = ExerciseReturn.NONE))
        assertEquals(1_500, state.summary.remainingKcal)
        assertEquals(sampleWeight, state.weight)
        viewModel.previousDay()
        assertEquals(2_000, state.summary.remainingKcal)
        assertNull(state.weight)
    }

    @Test
    fun `AC-08-1 has no goal without body data or for a minor`() = observing(viewModel.state) {
        goals.save(Goal(today, GoalChoice.Maintenance, 1_800, Macros(100, 200, 50)))
        profiles.save(sampleProfile.copy(body = null))
        assertNull(state.summary.goal)
        profiles.save(sampleProfile.copy(body = sampleBody.copy(birthDate = today.minusYears(16))))
        assertNull(state.summary.goal)
        profiles.profile.value = null
        assertNull(state.summary.goal)
        assertEquals(0, state.summary.returnedKcal)
    }

    @Test
    fun `AC-20-1 undoes a deletion with the same values`() = observing(viewModel.state) {
        eat()
        val entry = breakfast.single()
        viewModel.edit(entry)
        viewModel.deleteEdited()
        assertEquals(entry, state.deleted)
        viewModel.undoDelete()
        assertEquals(entry, breakfast.single())
        assertNull(state.deleted)
    }

    @Test
    fun `AC-14-4 keeps the editor open with a wrong amount`() = observing(viewModel.state) {
        eat()
        viewModel.edit(breakfast.single())
        viewModel.changeAmount("0")
        viewModel.saveEdited()
        assertEquals("0", state.editing?.editor?.text)
        assertEquals(300, state.summary.consumed.wholeKcal)
        viewModel.closeEditor()
        assertNull(state.editing)
    }

    @Test
    fun `AC-17-1 copies a meal to another day as new entries`() = observing(viewModel.state) {
        eat(date = today.minusDays(1))
        viewModel.previousDay()
        viewModel.startCopying(state.meals.first())
        viewModel.copyTo(today)
        assertNull(state.copying)
        viewModel.nextDay()
        viewModel.edit(breakfast.single())
        viewModel.changeAmount("10")
        viewModel.saveEdited()
        assertEquals(listOf(300, 20), diary.stored.map { it.nutrition.wholeKcal })
    }

    @Test
    fun `AC-13-2 does not copy to the future`() = observing(viewModel.state) {
        eat()
        viewModel.startCopying(state.meals.first())
        viewModel.copyTo(today.plusDays(1))
        assertEquals(1, diary.stored.size)
        viewModel.stopCopying()
        assertNull(state.copying)
    }

    @Test
    fun `ignores actions without something to change`() = observing(viewModel.state) {
        viewModel.changeAmount("1")
        viewModel.saveEdited()
        viewModel.deleteEdited()
        viewModel.undoDelete()
        viewModel.copyTo(today)
        assertTrue(diary.stored.isEmpty())
        assertNull(state.deleted)
    }

    @Test
    fun `AC-19-1 marks the shown day as complete`() = observing(viewModel.state) {
        viewModel.previousDay()
        viewModel.markComplete(true)
        assertEquals(true, viewModel.state.value.isComplete)
        viewModel.nextDay()
        assertEquals(false, viewModel.state.value.isComplete)
        viewModel.previousDay()
        viewModel.markComplete(false)
        assertEquals(false, viewModel.state.value.isComplete)
    }
}
