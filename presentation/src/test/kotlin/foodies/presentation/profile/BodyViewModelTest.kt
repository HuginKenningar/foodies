package foodies.presentation.profile

import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.profile.Activity
import foodies.domain.profile.BodyDraft
import foodies.domain.profile.toDraft
import foodies.domain.weight.Weight
import foodies.domain.weight.WeightHistory
import foodies.presentation.FakeGoalRepository
import foodies.presentation.FakeProfileRepository
import foodies.presentation.FakeWeightRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.sampleBody
import foodies.presentation.sampleProfile
import foodies.presentation.sampleToday
import foodies.presentation.sampleWeight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BodyViewModelTest : ViewModelTest() {
    private val macros = Macros(100, 200, 50)
    private val maintenance = Goal(sampleToday.minusDays(9), GoalChoice.Maintenance, 1_987, macros)

    private fun viewModel(
        profiles: FakeProfileRepository = FakeProfileRepository(),
        weights: FakeWeightRepository = FakeWeightRepository(),
        goals: FakeGoalRepository = FakeGoalRepository(),
    ) = BodyViewModel(profiles, weights, goals) { sampleToday }

    private fun BodyState.errors() =
        listOf(isMissingSex, hasWrongBirthDate, hasWrongHeight, hasWrongWeight, isMissingActivity)

    @Test
    fun `AC-01-1 asks for the body data and the weight`() {
        val profiles = FakeProfileRepository(initial = null)
        val weights = FakeWeightRepository(*emptyArray())
        val viewModel = viewModel(profiles, weights)
        assertTrue(viewModel.state.value.asksWeight)
        assertEquals(List(5) { false }, viewModel.state.value.errors())
        viewModel.save()
        assertEquals(List(5) { true }, viewModel.state.value.errors())
        viewModel.change { with(sampleBody) { BodyDraft(sex, birthDate, "165", activity) } }
        viewModel.save()
        assertEquals(listOf(false, false, false, true, false), viewModel.state.value.errors())
        viewModel.changeWeight("70")
        assertEquals(List(5) { false }, viewModel.state.value.errors())
        viewModel.save()
        assertEquals(sampleProfile, profiles.profile.value)
        assertEquals(listOf(sampleWeight), weights.history.value.entries)
        assertTrue(viewModel.state.value.isDone)
    }

    @Test
    fun `AC-02-2 proposes the new goal without applying it`() {
        val goals = FakeGoalRepository(maintenance)
        val viewModel = viewModel(goals = goals)
        assertFalse(viewModel.state.value.asksWeight)
        viewModel.change { copy(activity = Activity.ACTIVE) }
        viewModel.save()
        assertEquals(2_192, viewModel.state.value.proposal?.kcal)
        assertFalse(viewModel.state.value.isDone)
        assertEquals(listOf(maintenance), goals.goals.value)
        viewModel.acceptProposal()
        assertEquals(listOf(1_987, 2_192), goals.goals.value.map { it.kcal })
        assertEquals(sampleToday, goals.goals.value.last().validFrom)
        assertTrue(viewModel.state.value.isDone)
    }

    @Test
    fun `proposes nothing when the goal does not change`() {
        val viewModel = viewModel(goals = FakeGoalRepository(maintenance))
        viewModel.save()
        assertNull(viewModel.state.value.proposal)
        assertTrue(viewModel.state.value.isDone)
        viewModel.acceptProposal()
        assertNull(viewModel.state.value.proposal)
    }

    @Test
    fun `proposes nothing when the plan is no longer safe`() {
        val fast = GoalChoice.TargetWeight(GoalType.DEFICIT, Weight(60_000), sampleToday.plusDays(10))
        val viewModel = viewModel(goals = FakeGoalRepository(maintenance.copy(choice = fast)))
        viewModel.save()
        assertTrue(viewModel.state.value.isDone)
    }

    @Test
    fun `AC-02-1 does not save a wrong height when the weight is known`() {
        val profiles = FakeProfileRepository(sampleProfile.copy(body = null))
        val viewModel = viewModel(profiles)
        viewModel.change { sampleBody.toDraft().copy(height = "99") }
        viewModel.save()
        assertEquals(listOf(false, false, true, false, false), viewModel.state.value.errors())
        assertNull(profiles.profile.value?.body)
    }

    @Test
    fun `proposes nothing without a weight`() {
        val weights = FakeWeightRepository()
        val viewModel = viewModel(weights = weights, goals = FakeGoalRepository(maintenance))
        weights.history.value = WeightHistory()
        viewModel.save()
        assertTrue(viewModel.state.value.isDone)
    }
}
