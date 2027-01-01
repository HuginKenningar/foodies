package foodies.presentation.menus

import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.food.Amount
import foodies.domain.food.Food
import foodies.domain.food.FoodRepository
import foodies.domain.menu.MenuId
import foodies.domain.menu.MenuProblem
import foodies.presentation.FakeDiaryRepository
import foodies.presentation.FakeFoodRepository
import foodies.presentation.FakeMenuRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.menu
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

private object SlowFoods : FoodRepository by FakeFoodRepository() {
    override val foods: Flow<List<Food>> = MutableSharedFlow()
}

class MenuEditorViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz", kcal = 310.0)
    private val egg = food("egg", "Huevo")
    private val catalogMenu = menu("catalog", rice)
    private val ownMenu = menu("own", egg, isCustom = true)
    private val menus = FakeMenuRepository(catalogMenu, ownMenu)
    private val diary = FakeDiaryRepository()

    private fun editor(source: MenuSource) =
        MenuEditorViewModel(menus, FakeFoodRepository(rice, egg), diary, source) { "new" }

    private fun saved(id: String) = menus.menus.value.single { it.id == MenuId(id) }

    @Test
    fun `AC-32-2 explains what a menu needs`() {
        val viewModel = editor(MenuSource.Empty)
        observing(viewModel.state) {
            assertEquals(emptySet(), viewModel.state.value.problems)
            viewModel.save()
            assertEquals(setOf(MenuProblem.NAME, MenuProblem.INGREDIENTS), viewModel.state.value.problems)
            assertNull(viewModel.state.value.savedId)
            assertEquals(2, menus.menus.value.size)
        }
    }

    @Test
    fun `creates a menu with its ingredients`() {
        val viewModel = editor(MenuSource.Empty)
        observing(viewModel.state) {
            viewModel.change { copy(name = "Cena") }
            viewModel.toggleSlot(MealSlot.LUNCH)
            viewModel.toggleSlot(MealSlot.DINNER)
            viewModel.toggleSlot(MealSlot.LUNCH)
            assertEquals(emptyList(), viewModel.state.value.foods)
            viewModel.searchFood("huevo")
            assertEquals(listOf(egg), viewModel.state.value.foods)
            viewModel.addIngredient(egg)
            viewModel.addIngredient(rice)
            viewModel.addIngredient(rice)
            assertNull(viewModel.state.value.query)
            viewModel.changeAmount(1, "80")
            viewModel.changeAmount(2, "70")
            viewModel.removeIngredient(0)
            viewModel.save()
            assertEquals(MenuId("new"), viewModel.state.value.savedId)
            assertEquals(listOf(80.0, 70.0), saved("new").ingredients.map { it.amount.grams })
            assertEquals(setOf(MealSlot.DINNER), saved("new").slots)
        }
    }

    @Test
    fun `AC-32-1 a catalog menu is edited as a copy`() {
        editor(MenuSource.Copy(catalogMenu.id)).save()
        assertEquals(catalogMenu, saved("catalog"))
        assertEquals(catalogMenu.copy(id = MenuId("new"), isCustom = true), saved("new"))
    }

    @Test
    fun `edits an own menu in place`() {
        val viewModel = editor(MenuSource.Edition(ownMenu.id))
        viewModel.change { copy(name = "Otro") }
        viewModel.save()
        assertEquals("Otro", saved("own").name)
        assertEquals(2, menus.menus.value.size)
    }

    @Test
    fun `AC-16-1 turns a recorded meal into a menu`() = observing(editor(MenuSource.Empty).state) {
        diary.save(rice.toEntry(Amount.ofGrams(200.0), sampleToday, MealSlot.DINNER))
        diary.save(egg.toEntry(Amount.ofGrams(90.0), sampleToday, MealSlot.LUNCH))
        val viewModel = editor(MenuSource.RecordedMeal(sampleToday, MealSlot.DINNER))
        viewModel.change { copy(name = "Cena") }
        viewModel.save()
        assertEquals(620, saved("new").nutrition.wholeKcal)
        assertEquals(setOf(MealSlot.DINNER), saved("new").slots)
    }

    @Test
    fun `does not turn a meal with a deleted food into a menu`() {
        observing(editor(MenuSource.Empty).state) {
            diary.save(food("gone", "Gone").toEntry(Amount.ofGrams(200.0), sampleToday, MealSlot.DINNER))
        }
        val viewModel = editor(MenuSource.RecordedMeal(sampleToday, MealSlot.DINNER))
        observing(viewModel.state) { assertTrue(viewModel.state.value.hasDeletedFoods) }
    }

    @Test
    fun `waits for the menu before editing it`() {
        val slow = MenuEditorViewModel(FakeMenuRepository(), SlowFoods, diary, MenuSource.RecordedMeal(sampleToday, MealSlot.LUNCH))
        assertTrue(slow.state.value.isLoading)
        val viewModel = editor(MenuSource.Copy(catalogMenu.id))
        observing(viewModel.state) { assertFalse(viewModel.state.value.isLoading) }
        assertFalse(editor(MenuSource.Empty).state.value.isLoading)
    }

    @Test
    fun `new menus get different ids`() {
        repeat(2) {
            MenuEditorViewModel(menus, FakeFoodRepository(rice), diary, MenuSource.Copy(catalogMenu.id)).save()
        }
        assertEquals(4, menus.menus.value.map { it.id }.toSet().size)
    }
}
