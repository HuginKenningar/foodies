package foodies.presentation.menus

import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.food.Amount
import foodies.domain.goal.Goal
import foodies.domain.goal.GoalChoice
import foodies.domain.goal.Macros
import foodies.domain.menu.DietChoice
import foodies.domain.menu.MenuFilter
import foodies.domain.menu.MenuOrigin
import foodies.domain.menu.MenuTag
import foodies.presentation.FakeDiaryRepository
import foodies.presentation.FakeExerciseRepository
import foodies.presentation.FakeGoalRepository
import foodies.presentation.FakeMenuRepository
import foodies.presentation.FakeProfileRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.menu
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MenusViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz")
    private val menus = FakeMenuRepository(menu("big", rice, 500.0), menu("mine", rice, 100.0, isCustom = true))
    private val diary = FakeDiaryRepository()
    private val goals = FakeGoalRepository()
    private val viewModel = MenusViewModel(
        menus, diary, FakeExerciseRepository(), FakeProfileRepository(), goals, sampleToday,
    )
    private val currentDay = MenusViewModel(
        menus, diary, FakeExerciseRepository(), FakeProfileRepository(), goals,
    )
    private val state get() = viewModel.state.value
    private val names get() = state.menus.map { it.name }

    @Test
    fun `AC-33-1 AC-33-2 filters and counts the menus`() = observing(viewModel.state) {
        assertEquals(listOf("big", "mine"), names)
        viewModel.change { copy(origin = MenuOrigin.CUSTOM) }
        assertEquals(listOf("mine"), names)
        assertEquals(mapOf(MenuOrigin.ALL to 2, MenuOrigin.CATALOG to 1, MenuOrigin.CUSTOM to 1), state.counts)
        viewModel.change { copy(origin = MenuOrigin.ALL, maxKcal = 300) }
        assertEquals(listOf("mine"), names)
    }

    @Test
    fun `AC-33-3 shows the menus that fit in the calories left`() = observing(viewModel.state) {
        assertNull(state.remainingKcal)
        viewModel.showOnlyFitting(true)
        assertEquals(listOf("big", "mine"), names)
        goals.save(Goal(sampleToday, GoalChoice.Maintenance, 1_200, Macros(100, 100, 40)))
        diary.save(rice.toEntry(Amount.ofGrams(200.0), sampleToday, MealSlot.LUNCH))
        assertEquals(800, state.remainingKcal)
        assertEquals(listOf("mine"), names)
        viewModel.change { copy(maxKcal = 100) }
        assertEquals(emptyList(), names)
    }

    @Test
    fun `AC-33-3 uses the calories left on the current day`() = observing(currentDay.state) {
        goals.save(Goal(sampleToday, GoalChoice.Maintenance, 1_200, Macros(100, 100, 40)))
        diary.save(rice.toEntry(Amount.ofGrams(200.0), sampleToday, MealSlot.LUNCH))
        assertEquals(1_200, currentDay.state.value.remainingKcal)
    }

    @Test
    fun `AC-33-4 counts and clears the filters keeping the search`() = observing(viewModel.state) {
        assertEquals(0, state.activeFilters)
        viewModel.change { copy(MenuOrigin.CATALOG, "b", MealSlot.LUNCH, DietChoice.VEGAN, maxMinutes = 30) }
        viewModel.showOnlyFitting(true)
        assertEquals(4, state.activeFilters)
        listOf(MenuTag.LOW_FODMAP, MenuTag.DEFICIT).forEach(viewModel::toggle)
        assertEquals(setOf(MenuTag.LOW_FODMAP, MenuTag.DEFICIT), state.filter.tags)
        assertEquals(6, state.activeFilters)
        viewModel.clearFilters()
        assertEquals(0, state.activeFilters)
        assertEquals(MenuFilter(MenuOrigin.CATALOG, "b"), state.filter)
    }
}
