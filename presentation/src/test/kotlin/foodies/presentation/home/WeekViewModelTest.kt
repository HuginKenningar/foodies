package foodies.presentation.home

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.household.mondayOf
import foodies.domain.menu.MenuIngredient
import foodies.domain.pantry.PantryItem
import foodies.domain.profile.AppMode
import foodies.presentation.FakeDiaryRepository
import foodies.presentation.FakeFamilyLinkRepository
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
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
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
    private val family = FakeFamilyLinkRepository()
    private val viewModel =
        WeekViewModel(household, pantry, FakeMenuRepository(risotto, soup), diary, profiles, family, sampleToday)
    private val state get() = viewModel.state.value
    private val dish get() = checkNotNull(state.selected).dishes.single()
    private val ration get() = state.rations.values.singleOrNull()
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
        assertEquals(listOf(ana, leo), state.days.first { it.date == sampleToday }.meals.last().eaters)
        viewModel.close()
        assertNull(state.selected)
    }

    @Test
    fun `AC-40-2 counts the guests without going below zero`() = observing(viewModel.state) {
        selectRisotto()
        repeat(3) { viewModel.changeGuests(1) }
        assertEquals(5.0, dish.servings.value)
        viewModel.changeGuests(-9)
        assertEquals(2.0, dish.servings.value)
        assertEquals(200.0, state.selected?.ingredients?.single()?.amount?.grams)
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
        assertEquals(soup, dish.menu)
        viewModel.replaceDish(soup)
        assertEquals("", state.query)
        viewModel.chooseDish(risotto)
        assertEquals(risotto, dish.menu)
        viewModel.removeDish(risotto)
        assertEquals(emptyList(), state.selected?.dishes)
    }

    @Test
    fun `AC-38-1 shows what is missing from today on`() = observing(viewModel.state) {
        selectRisotto()
        assertEquals(listOf(MenuIngredient(rice, Amount.ofGrams(50.0))), state.shortage.missing)
        viewModel.nextWeek()
        assertEquals(mondayOf(sampleToday).plusDays(7), state.days.first().date)
        assertTrue(state.shortage.missing.isEmpty())
        repeat(2) { viewModel.previousWeek() }
        viewModel.select(MealMoment(sampleToday.minusDays(7), HomeMeal.LUNCH))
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
        viewModel.recordRation(risotto)
        viewModel.select(lunch)
        viewModel.recordRation(risotto)
        selectRisotto()
        assertEquals(null, ration)
        viewModel.recordRation(risotto)
        viewModel.cook()
        assertEquals(Ration.OFFERED, ration)
        repeat(2) { viewModel.recordRation(risotto) }
        assertEquals(Ration.RECORDED, ration)
        val entry = diary.stored.single()
        assertEquals(MealSlot.LUNCH, entry.slot)
        assertEquals(sampleToday, entry.date)
        assertEquals(100.0, entry.amount.grams)
    }

    @Test
    fun `AC-42-1 offers the ration of each meal`() = observing(viewModel.state) {
        selectRisotto()
        viewModel.cook()
        viewModel.recordRation(risotto)
        val others = listOf(MealMoment(sampleToday.plusDays(1), HomeMeal.LUNCH) to risotto, lunch.copy(meal = HomeMeal.DINNER) to risotto)
        others.forEach { (moment, dish) ->
            viewModel.select(moment)
            viewModel.chooseDish(dish)
            viewModel.cook()
            assertEquals(Ration.OFFERED, ration)
        }
        viewModel.select(lunch)
        viewModel.undoCooking()
        viewModel.replaceDish(risotto)
        viewModel.chooseDish(soup)
        viewModel.cook()
        assertEquals(Ration.OFFERED, ration)
    }

    @Test
    fun `AC-59-3 AC-59-4 AC-59-7 shares two dishes`() = observing(viewModel.state) {
        selectRisotto()
        viewModel.chooseDish(soup)
        fun servings() = state.selected?.dishes?.map { it.servings.value }
        assertEquals(listOf(2.0, 0.0), servings())
        viewModel.serve(ana, soup)
        repeat(2) { viewModel.changeGuests(1) }
        viewModel.changeDishGuests(checkNotNull(state.selected).dishes.last(), 9)
        assertEquals(listOf(1.0, 3.0), servings())
        viewModel.changeDishGuests(checkNotNull(state.selected).dishes.last(), -9)
        assertEquals(listOf(3.0, 1.0), servings())
        viewModel.cook()
        viewModel.recordRation(soup)
        assertEquals(mapOf(risotto.id to Ration.OFFERED, soup.id to Ration.RECORDED), state.rations)
    }

    @Test
    fun `AC-42-2 does not offer the ration without a diet`() = observing(viewModel.state) {
        selectRisotto()
        viewModel.cook()
        listOf(sampleProfile.copy(mode = AppMode.MEALS), null).forEach {
            profiles.profile.value = it
            assertEquals(null, ration)
        }
    }

    @Test
    fun `AC-40-4 starts on the monday of this week`() {
        val current = WeekViewModel(household, pantry, FakeMenuRepository(), diary, profiles, family)
        observing(current.state) { assertEquals(mondayOf(LocalDate.now()), current.state.value.days.first().date) }
    }
}
