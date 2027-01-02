package foodies.presentation.home

import foodies.domain.household.HomeMeal
import foodies.domain.household.UsualMeal
import foodies.domain.menu.Diet
import foodies.presentation.FakeHouseholdRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.ana
import foodies.presentation.leo
import java.time.DayOfWeek
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FamilyViewModelTest : ViewModelTest() {
    private val household = FakeHouseholdRepository(leo)
    private val viewModel = FamilyViewModel(household) { "ana" }
    private val state get() = viewModel.state.value
    private val mondayLunch = UsualMeal(DayOfWeek.MONDAY, HomeMeal.LUNCH)

    @Test
    fun `AC-39-1 adds a member with a name, a diet and the usual meals`() = observing(viewModel.state) {
        viewModel.add()
        assertEquals(true, state.editor?.isNew)
        viewModel.save()
        assertEquals(false, state.editor?.canSave)
        viewModel.change { copy(name = " Ana ", diet = Diet.VEGAN) }
        viewModel.toggle(mondayLunch)
        viewModel.save()
        assertNull(state.editor)
        assertEquals(listOf(ana.copy(diet = Diet.VEGAN, usualMeals = ana.usualMeals - mondayLunch), leo), state.members)
    }

    @Test
    fun `edits and removes a member`() = observing(viewModel.state) {
        viewModel.edit(leo)
        assertEquals(false, state.editor?.isNew)
        repeat(2) { viewModel.toggle(mondayLunch) }
        viewModel.save()
        assertEquals(listOf(leo), state.members)
        viewModel.change { copy(name = "x") }
        viewModel.toggle(mondayLunch)
        viewModel.save()
        viewModel.delete()
        assertEquals(listOf(leo), state.members)
        viewModel.edit(leo)
        viewModel.delete()
        assertTrue(state.members.isEmpty())
    }

    @Test
    fun `gives a different identifier to each member`() {
        val viewModel = FamilyViewModel(household)
        observing(viewModel.state) {
            val ids = List(2) {
                viewModel.add()
                viewModel.state.value.editor?.member?.id
            }
            assertNotEquals(ids.first(), ids.last())
            assertFalse(viewModel.state.value.editor?.canSave ?: true)
        }
    }
}
