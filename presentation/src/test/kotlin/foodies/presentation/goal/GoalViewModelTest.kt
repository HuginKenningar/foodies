package foodies.presentation.goal

import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.GoalType
import foodies.domain.goal.Macros
import foodies.domain.goal.PlanResult
import foodies.domain.goal.Rejection
import foodies.domain.profile.Profile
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
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GoalViewModelTest : ViewModelTest() {
    private val goals = FakeGoalRepository()
    private val weights = FakeWeightRepository()

    private fun viewModel(profile: Profile? = sampleProfile, goals: FakeGoalRepository = this.goals) =
        GoalViewModel(FakeProfileRepository(profile), weights, goals) { sampleToday }.apply { reloadIfMissing() }

    private val GoalViewModel.now get() = state.value

    @Test
    fun `AC-05-1 saves maintenance without a notice`() {
        val viewModel = viewModel()
        viewModel.change { copy(type = GoalType.MAINTENANCE) }
        viewModel.save()
        assertEquals(1_987, goals.goals.value.single().kcal)
        assertEquals(GoalStep.DONE, viewModel.now.step)
    }

    @Test
    fun `a new goal keeps the accepted adjustment`() {
        val current = Goal(sampleToday.minusDays(1), GoalChoice.Maintenance, 2_087, Macros(1, 2, 3), adjustmentKcal = 100)
        val goals = FakeGoalRepository(current)
        viewModel(goals = goals).save()
        assertEquals(2_087, goals.goals.value.last().kcal)
        assertEquals(100, goals.goals.value.last().adjustmentKcal)
    }

    @Test
    fun `AC-09-1 does not save the first deficit until the notice is accepted`() {
        val viewModel = viewModel()
        viewModel.change { copy(isByDate = false, percent = " 10 ") }
        viewModel.save()
        assertTrue(viewModel.now.asksNotice)
        assertTrue(goals.goals.value.isEmpty())
        viewModel.dismissNotice()
        assertFalse(viewModel.now.asksNotice)
        viewModel.save()
        viewModel.acceptNotice()
        val saved = goals.goals.value.single()
        assertEquals(GoalChoice.Percentage(GoalType.DEFICIT, 10), saved.choice)
        assertEquals(1_788, saved.kcal)
        assertEquals(sampleToday, saved.validFrom)
        assertFalse(viewModel.now.asksNotice)
    }

    @Test
    fun `starts from the current goal and does not repeat the notice`() {
        val choices = listOf(
            GoalChoice.TargetWeight(GoalType.DEFICIT, Weight(64_000), sampleToday.plusDays(168)),
            GoalChoice.Percentage(GoalType.SURPLUS, 5),
        )
        choices.forEach { choice ->
            val goals = FakeGoalRepository(Goal(sampleToday.minusDays(1), choice, 1_700, Macros(1, 2, 3)))
            val viewModel = viewModel(goals = goals)
            assertEquals(choice, viewModel.now.input.toChoice())
            viewModel.save()
            assertEquals(GoalStep.DONE, viewModel.now.step)
            assertEquals(2, goals.goals.value.size)
        }
        val maintenance = Goal(sampleToday, GoalChoice.Maintenance, 1_987, Macros(1, 2, 3))
        assertEquals(GoalType.MAINTENANCE, viewModel(goals = FakeGoalRepository(maintenance)).now.input.type)
    }

    @Test
    fun `AC-07-2 takes one of the safe alternatives`() {
        val viewModel = viewModel()
        viewModel.change { copy(weight = "64") }
        assertNull(viewModel.now.result)
        viewModel.change { copy(isByDate = false, percent = "x") }
        assertNull(viewModel.now.result)
        viewModel.change { copy(isByDate = true, date = sampleToday.plusDays(60)) }
        val unsafe = assertIs<PlanResult.Unsafe>(viewModel.now.result)
        assertNull(viewModel.now.goal)
        viewModel.save()
        assertFalse(viewModel.now.asksNotice)
        unsafe.alternatives.forEach { alternative ->
            viewModel.choose(alternative.choice)
            assertEquals(alternative, viewModel.now.plan)
            assertEquals(alternative.kcal, viewModel.now.goal?.kcal)
        }
    }

    @Test
    fun `AC-05-3 AC-07-3 does not save a rejected goal`() {
        val viewModel = viewModel()
        viewModel.change { copy(weight = "75", date = sampleToday.plusDays(90)) }
        assertEquals(PlanResult.Rejected(Rejection.CONTRADICTS_TYPE), viewModel.now.result)
        viewModel.acceptNotice()
        viewModel.change { copy(weight = "45") }
        assertEquals(PlanResult.Rejected(Rejection.UNDERWEIGHT), viewModel.now.result)
        assertTrue(goals.goals.value.isEmpty())
    }

    @Test
    fun `AC-10-3 does not save macros over the goal`() {
        val viewModel = viewModel()
        viewModel.changeMacros { copy(protein = "1") }
        assertEquals(MacrosInput(protein = "1"), viewModel.now.macros)
        assertEquals(0, viewModel.now.macrosExcess)
        viewModel.change { copy(type = GoalType.MAINTENANCE) }
        viewModel.changeMacros { MacrosInput("100", "300", "50") }
        assertEquals(63, viewModel.now.macrosExcess)
        viewModel.save()
        listOf(MacrosInput("x", "1", "1"), MacrosInput("1", "", "1"), MacrosInput("1", "1", "2001"), MacrosInput("1", "-1", "1")).forEach {
            viewModel.changeMacros { it }
            assertNull(viewModel.now.goal)
            assertEquals(0, viewModel.now.macrosExcess)
            viewModel.save()
        }
        assertTrue(goals.goals.value.isEmpty())
        viewModel.changeMacros { MacrosInput("100", "200", "50") }
        viewModel.save()
        assertEquals(Macros(100, 200, 50), goals.goals.value.single().macros)
    }

    @Test
    fun `AC-08-1 explains what is missing or not allowed`() {
        assertEquals(GoalStep.NEEDS_BODY, viewModel(sampleProfile.copy(body = null)).now.step)
        assertEquals(GoalStep.NEEDS_BODY, viewModel(profile = null).now.step)
        val minor = sampleBody.copy(birthDate = sampleToday.minusYears(16))
        assertEquals(GoalStep.NOT_ALLOWED, viewModel(sampleProfile.copy(body = minor)).now.step)
        weights.history.value = WeightHistory()
        val viewModel = viewModel()
        assertEquals(GoalStep.NEEDS_WEIGHT, viewModel.now.step)
        viewModel.change { copy(type = GoalType.MAINTENANCE) }
        assertNull(viewModel.now.result)
        viewModel.save()
        weights.history.value = WeightHistory(listOf(sampleWeight))
        viewModel.reloadIfMissing()
        assertEquals(GoalStep.EDITING, viewModel.now.step)
        assertEquals(Weight(70_000), viewModel.now.currentWeight)
        viewModel.change { copy(type = GoalType.MAINTENANCE) }
        viewModel.reloadIfMissing()
        assertEquals(GoalType.MAINTENANCE, viewModel.now.input.type)
    }
}
