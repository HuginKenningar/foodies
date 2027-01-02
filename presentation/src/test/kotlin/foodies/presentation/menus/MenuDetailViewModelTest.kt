package foodies.presentation.menus

import foodies.domain.menu.MenuId
import foodies.domain.profile.AppMode
import foodies.presentation.FakeMenuRepository
import foodies.presentation.FakeProfileRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.menu
import foodies.presentation.sampleProfile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MenuDetailViewModelTest : ViewModelTest() {
    private val menus = FakeMenuRepository(menu("other", food("a", "A")), menu("rice", food("b", "B")))
    private val profiles = FakeProfileRepository()
    private val viewModel = MenuDetailViewModel(menus, profiles, MenuId("rice"))
    private val state get() = viewModel.state.value

    @Test
    fun `AC-31-2 updates the amounts with the servings`() = observing(viewModel.state) {
        assertEquals(400, state.prepared?.nutrition?.wholeKcal)
        viewModel.changeServings(3)
        assertEquals(1_600, state.prepared?.nutrition?.wholeKcal)
        assertEquals(400, state.menu?.nutrition?.wholeKcal)
        viewModel.changeServings(-9)
        assertEquals(1, state.servings)
        viewModel.changeServings(99)
        assertEquals(20, state.servings)
    }

    @Test
    fun `AC-01-3 only meals does not record in the diary`() = observing(viewModel.state) {
        assertTrue(state.canRecord)
        profiles.save(sampleProfile.copy(mode = AppMode.MEALS))
        assertFalse(state.canRecord)
        profiles.profile.value = null
        assertFalse(state.canRecord)
    }

    @Test
    fun `deletes the menu`() = observing(viewModel.state) {
        viewModel.delete()
        assertTrue(state.isDeleted)
        assertNull(state.menu)
        assertNull(state.prepared)
    }
}
