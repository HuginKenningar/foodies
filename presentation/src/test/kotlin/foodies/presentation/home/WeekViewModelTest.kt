package foodies.presentation.home

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.PantryItem
import foodies.domain.profile.AppMode
import foodies.presentation.FakeDiaryRepository
import foodies.presentation.FakeHouseholdRepository
import foodies.presentation.FakeMenuRepository
import foodies.presentation.FakePantryRepository
import foodies.presentation.FakeProfileRepository
import foodies.presentation.ViewModelTest
import foodies.presentation.ana
import foodies.presentation.food
import foodies.presentation.leo
import foodies.presentation.menu
import foodies.presentation.sampleProfile
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WeekViewModelTest : ViewModelTest() {
    private val rice = food("rice", "Arroz")
    private val risotto = menu("risotto", rice, grams = 100.0)
    private val soup = menu("soup", rice, grams = 50.0).copy(slots = setOf(MealSlot.DINNER))
    private val household = FakeHouseholdRepository(ana, leo)
    private val pantry = FakePantryRepository(household, PantryItem(1, rice, Amount.ofGrams(150.0)))
    private val diary = FakeDiaryRepository()
    private val profiles = FakeProfileRepository()
    private val viewModel =
        WeekViewModel(household, pantry, FakeMenuRepository(risotto, soup), diary, profiles, sampleToday)
    private val state get() = viewModel.state.value
    private val lunch = MealMoment(sampleToday, HomeMeal.LUNCH)

    private fun selectRisotto() {
        viewModel.select(lunch)
        viewModel.chooseDish(risotto)
    }

    @Test
    fun `AC-40-1 changes who eats in one meal`() = observing(viewModel.state) {
        viewModel.setHome(ana, isHome = false)
        viewModel.select(lunch)
        viewModel.setHome(ana, isHome = false)
        assertEquals(listOf(leo), state.selected?.eaters)
        assertEquals(listOf(ana, leo), state.days.first().meals.last().eaters)
        viewModel.close()
        assertNull(state.selected)
    }

    @Test
    fun `AC-40-2 counts the guests without going below zero`() = observing(viewModel.state) {
        selectRisotto()
        repeat(3) { viewModel.changeGuests(1) }
        assertEquals(5, state.selected?.servings)
        viewModel.changeGuests(-9)
        assertEquals(2, state.selected?.servings)
        assertEquals(200.0, state.selected?.dish?.ingredients?.single()?.amount?.grams)
    }

    @Test
    fun `searches a dish for the meal`() = observing(viewModel.state) {
        viewModel.searchDish("sou")
        assertTrue(state.matches.isEmpty())
        viewModel.select(lunch)
        assertEquals(listOf(soup), state.matches)
        viewModel.searchDish("")
        assertEquals(listOf(risotto), state.matches)
        viewModel.chooseDish(soup)
        assertNull(state.query)
        assertTrue(state.matches.isEmpty())
        assertEquals(soup, state.selected?.menu)
        viewModel.removeDish()
        assertNull(state.selected?.menu)
    }

    @Test
    fun `AC-38-1 shows what is missing from today on`() = observing(viewModel.state) {
        selectRisotto()
        assertEquals(listOf(MenuIngredient(rice, Amount.ofGrams(50.0))), state.shortage.missing)
        viewModel.nextWeek()
        assertEquals(sampleToday.plusDays(7), state.days.first().date)
        assertTrue(state.shortage.missing.isEmpty())
        repeat(2) { viewModel.previousWeek() }
        viewModel.select(MealMoment(sampleToday.minusDays(1), HomeMeal.LUNCH))
        viewModel.chooseDish(risotto)
        assertTrue(state.shortage.missing.isEmpty())
    }

    @Test
    fun `AC-37-1 AC-37-3 cooks once and undoes it`() = observing(viewModel.state) {
        viewModel.select(lunch)
        viewModel.cook()
        assertTrue(pantry.cooked.isEmpty())
        viewModel.chooseDish(risotto)
        repeat(2) { viewModel.cook() }
        assertEquals(150.0, pantry.cooked.single().single().amount.grams)
        viewModel.changeGuests(1)
        assertEquals(0, state.selected?.guests)
        viewModel.undoCooking()
        assertEquals(false, state.selected?.isCooked)
        assertTrue(pantry.cooked.isEmpty())
    }

    @Test
    fun `AC-42-1 offers the own ration after cooking`() = observing(viewModel.state) {
        viewModel.recordRation()
        viewModel.select(lunch)
        viewModel.recordRation()
        selectRisotto()
        assertEquals(Ration.NOT_OFFERED, state.ration)
        viewModel.recordRation()
        viewModel.cook()
        assertEquals(Ration.OFFERED, state.ration)
        repeat(2) { viewModel.recordRation() }
        assertEquals(Ration.RECORDED, state.ration)
        val entry = diary.stored.single()
        assertEquals(MealSlot.LUNCH, entry.slot)
        assertEquals(sampleToday, entry.date)
        assertEquals(100.0, entry.amount.grams)
    }

    @Test
    fun `AC-42-1 offers the ration of each meal`() = observing(viewModel.state) {
        selectRisotto()
        viewModel.cook()
        viewModel.recordRation()
        val others = listOf(MealMoment(sampleToday.plusDays(1), HomeMeal.LUNCH) to risotto, lunch.copy(meal = HomeMeal.DINNER) to risotto)
        others.forEach { (moment, dish) ->
            viewModel.select(moment)
            viewModel.chooseDish(dish)
            viewModel.cook()
            assertEquals(Ration.OFFERED, state.ration)
        }
        viewModel.select(lunch)
        viewModel.undoCooking()
        viewModel.chooseDish(soup)
        viewModel.cook()
        assertEquals(Ration.OFFERED, state.ration)
    }

    @Test
    fun `AC-42-2 does not offer the ration without a diet`() = observing(viewModel.state) {
        selectRisotto()
        viewModel.cook()
        listOf(sampleProfile.copy(mode = AppMode.MEALS), null).forEach {
            profiles.profile.value = it
            assertEquals(Ration.NOT_OFFERED, state.ration)
        }
    }

    @Test
    fun `starts today`() {
        val current = WeekViewModel(household, pantry, FakeMenuRepository(), diary, profiles)
        observing(current.state) { assertFalse(current.state.value.days.isEmpty()) }
    }
}
