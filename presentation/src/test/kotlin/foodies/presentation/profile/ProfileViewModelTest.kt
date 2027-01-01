package foodies.presentation.profile

import foodies.domain.exercise.ExerciseReturn
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import foodies.domain.profile.AppMode
import foodies.domain.profile.ThemeChoice
import foodies.domain.weight.Weight
import foodies.presentation.FakeGoalRepository
import foodies.presentation.FakeProfileRepository
import foodies.presentation.FakeWeightRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.sampleBody
import foodies.presentation.sampleProfile
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ProfileViewModelTest : ViewModelTest() {
    private val profiles = FakeProfileRepository()
    private val weights = FakeWeightRepository()
    private val goal = Goal(sampleToday, GoalChoice.Maintenance, 2_087, Macros(100, 200, 50), adjustmentKcal = 100)
    private val viewModel = ProfileViewModel(profiles, weights, FakeGoalRepository(goal)) { sampleToday }
    private val state get() = viewModel.state.value

    @Test
    fun `AC-03-1 AC-04-2 shows weight, goal and daily expenditure`() = observing(viewModel.state) {
        assertEquals(ProfileState(sampleProfile, Weight(70_000), goal, dailyKcal = 2_087), state)
        weights.delete(sampleToday)
        assertNull(state.weight)
        assertNull(state.dailyKcal)
    }

    @Test
    fun `AC-01-4 changes the mode and keeps the data`() = observing(viewModel.state) {
        assertTrue(state.isDiet)
        viewModel.chooseMode(AppMode.MEALS)
        assertFalse(state.isDiet)
        assertEquals(sampleBody, profiles.profile.value?.body)
    }

    @Test
    fun `AC-26-1 AC-48-1 changes the exercise return and the theme`() = observing(viewModel.state) {
        viewModel.chooseExerciseReturn(ExerciseReturn.HALF)
        viewModel.chooseTheme(ThemeChoice.SYSTEM)
        assertEquals(sampleProfile.copy(exerciseReturn = ExerciseReturn.HALF, theme = ThemeChoice.SYSTEM), state.profile)
    }

    @Test
    fun `AC-08-1 hides the goal of a minor`() = observing(viewModel.state) {
        profiles.save(sampleProfile.copy(body = sampleBody.copy(birthDate = sampleToday.minusYears(16))))
        assertNull(state.goal)
    }

    @Test
    fun `changes nothing before the profile exists`() = observing(viewModel.state) {
        profiles.profile.value = null
        viewModel.chooseMode(AppMode.MEALS)
        assertNull(profiles.profile.value)
        assertNull(state.goal)
        assertNull(state.dailyKcal)
    }

    @Test
    fun `AC-04-2 shows the expenditure without a goal`() {
        val viewModel = ProfileViewModel(profiles, weights, FakeGoalRepository()) { sampleToday }
        observing(viewModel.state) {
            assertNull(viewModel.state.value.goal)
            assertEquals(1_987, viewModel.state.value.dailyKcal)
        }
    }
}
