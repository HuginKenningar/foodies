package foodies.presentation.diary

import foodies.domain.diary.MealSlot
import foodies.domain.diary.toEntry
import foodies.domain.food.Amount
import foodies.domain.food.Piece
import foodies.presentation.FakeDiaryRepository
import foodies.presentation.FakeFoodRepository
import foodies.presentation.FakeMenuRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.food
import foodies.presentation.menu
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AddFoodViewModelTest : ViewModelTest() {
    private val monday = LocalDate.of(2026, 3, 2)
    private val rice = food("rice", "Arroz")
    private val egg = food("egg", "Huevo", piece = Piece(Amount.ofGrams(55.0)))
    private val paella = menu("Paella", rice, grams = 250.0)
    private val diary = FakeDiaryRepository()
    private val viewModel = AddFoodViewModel(FakeFoodRepository(rice, egg), FakeMenuRepository(paella), diary) { LocalTime.of(9, 0) }
    private val state get() = viewModel.state.value

    @Test
    fun `opens on the meal of the hour or the chosen one`() = observing(viewModel.state) {
        assertFalse(state.isOpen)
        viewModel.open(monday)
        assertEquals(MealSlot.BREAKFAST, state.target?.slot)
        viewModel.open(monday, MealSlot.DINNER)
        assertEquals(AddFoodState.Target(monday, MealSlot.DINNER), state.target)
        viewModel.close()
        assertFalse(state.isOpen)
    }

    @Test
    fun `AC-14-1 saves the food in the chosen meal and closes`() = observing(viewModel.state) {
        viewModel.open(monday)
        viewModel.search("arroz")
        viewModel.select(state.matches.single())
        viewModel.chooseSlot(MealSlot.LUNCH)
        viewModel.changeAmount("150")
        viewModel.save()
        assertEquals(rice.toEntry(Amount.ofGrams(150.0), monday, MealSlot.LUNCH).copy(id = 1), diary.stored.single())
        assertEquals(300, diary.stored.single().nutrition.wholeKcal)
        assertFalse(state.isOpen)
    }

    @Test
    fun `AC-14-3 saves pieces as grams`() = observing(viewModel.state) {
        viewModel.open(monday)
        viewModel.search("huevo")
        viewModel.select(state.matches.single())
        viewModel.measureInPieces(false)
        assertEquals("55", state.selected?.editor?.text)
        viewModel.measureInPieces(true)
        viewModel.changeAmount("2")
        viewModel.save()
        assertEquals(Amount.ofGrams(110.0), diary.stored.single().amount)
    }

    @Test
    fun `AC-14-4 does not save a wrong amount`() = observing(viewModel.state) {
        viewModel.open(monday)
        viewModel.search("arroz")
        viewModel.select(state.matches.single())
        viewModel.changeAmount("-1")
        viewModel.save()
        assertTrue(diary.stored.isEmpty())
        assertTrue(state.isOpen)
    }

    @Test
    fun `AC-15-2 shows the recent foods first`() = observing(viewModel.state) {
        assertTrue(state.matches.isEmpty())
        diary.save(egg.toEntry(Amount.ofGrams(55.0), monday, MealSlot.LUNCH))
        assertEquals(listOf(egg), state.matches.map { it.food })
    }

    @Test
    fun `AC-15-3 offers to create a food without results`() = observing(viewModel.state) {
        viewModel.open(monday)
        assertFalse(state.canCreateFood)
        viewModel.search("Quinoto")
        assertTrue(state.canCreateFood)
        viewModel.search("huevo")
        assertFalse(state.canCreateFood)
    }

    @Test
    fun `AC-14-2 AC-15-1 finds a menu and saves its portions`() = observing(viewModel.state) {
        viewModel.open(monday)
        viewModel.search("paella")
        viewModel.select(state.matches.single())
        assertEquals("1", state.selected?.editor?.text)
        viewModel.changeAmount("1,5")
        viewModel.save()
        assertEquals(750, diary.stored.single().nutrition.wholeKcal)
        viewModel.open(monday)
        viewModel.select(state.matches.single())
        assertEquals("1,5", state.selected?.editor?.text)
        assertEquals(true, state.selected?.editor?.isMenu)
    }

    @Test
    fun `AC-14-2 opens with a chosen menu`() = observing(viewModel.state) {
        viewModel.openWith(paella, monday)
        assertEquals(500, state.selected?.editor?.nutrition?.wholeKcal)
        assertEquals(AddFoodState.Target(monday, MealSlot.BREAKFAST), state.target)
    }

    @Test
    fun `goes back to the search keeping the query`() = observing(viewModel.state) {
        viewModel.open(monday)
        viewModel.search("arroz")
        viewModel.select(state.matches.single())
        viewModel.backToSearch()
        assertNull(state.selected)
        assertEquals("arroz", state.query)
    }

    @Test
    fun `ignores actions without a food or a meal`() = observing(viewModel.state) {
        viewModel.chooseSlot(MealSlot.LUNCH)
        viewModel.changeAmount("3")
        viewModel.measureInPieces(true)
        viewModel.save()
        viewModel.open(monday)
        viewModel.save()
        viewModel.close()
        viewModel.search("arroz")
        viewModel.select(state.matches.single())
        viewModel.save()
        assertTrue(diary.stored.isEmpty())
        assertFalse(state.isOpen)
    }
}
