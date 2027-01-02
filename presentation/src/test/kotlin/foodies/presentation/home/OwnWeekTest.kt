package foodies.presentation.home

import foodies.domain.diary.MealSlot
import foodies.domain.food.Amount
import foodies.domain.household.Attendance
import foodies.domain.household.FamilyCode
import foodies.domain.household.HomeMeal
import foodies.domain.household.MealMoment
import foodies.domain.household.MemberId
import foodies.domain.pantry.PantryItem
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
import foodies.presentation.sampleToday
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OwnWeekTest : ViewModelTest() {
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
    private val lunch = MealMoment(sampleToday, HomeMeal.LUNCH)

    private fun selectRisotto() {
        viewModel.select(lunch)
        viewModel.chooseDish(risotto)
    }

    @Test
    fun `AC-61-1 AC-61-3 AC-61-4 records the own size`() = observing(viewModel.state) {
        family.useCode(FamilyCode.random())
        selectRisotto()
        viewModel.changeGuests(1)
        viewModel.resize(ana, 2)
        viewModel.resizeGuests(risotto, -1)
        assertEquals(3.25, dish.servings.value)
        viewModel.cook()
        viewModel.resize(ana, 1)
        assertEquals(3.25, dish.servings.value)
        family.identify(ana.id)
        viewModel.recordRation(risotto)
        assertEquals(150.0, diary.stored.single().amount.grams)
    }

    @Test
    fun `AC-52-9 marks if the owner of the phone eats at home`() = observing(viewModel.state) {
        viewModel.setOwnHome(lunch, isHome = false)
        viewModel.select(lunch)
        assertEquals(listOf(ana, leo), state.selected?.eaters)
        family.useCode(FamilyCode.random())
        family.identify(leo.id)
        assertEquals(leo.id, state.me)
        viewModel.setOwnHome(lunch, isHome = false)
        val meal = checkNotNull(state.selected)
        assertEquals(listOf(ana), meal.eaters)
        assertEquals(Attendance(leo, isHome = false), state.ownAttendance(meal))
        listOf(null, MemberId("gone")).forEach { assertNull(state.copy(me = it).ownAttendance(meal)) }
        assertNull(state.copy(today = sampleToday.plusDays(1)).ownAttendance(meal))
    }
}
